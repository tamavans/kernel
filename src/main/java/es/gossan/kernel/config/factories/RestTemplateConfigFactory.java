package es.gossan.kernel.config.factories;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

import javax.net.ssl.SSLContext;

import org.apache.commons.io.IOUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RestTemplateConfigFactory {

    private static final String HTTP_PROTOCOL = "http";
    private static final String HTTPS_PROTOCOL = "https";
    /**
     * En milisegundos.
     */
    private static final int TIMEOUT = 1000 * 60 * 10;

    @Bean(name = "restTemplate")
    public RestTemplate create() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException {
        // accept all....
        TrustStrategy trustStrategy = (cert, authType) -> true;

        SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(trustStrategy).build();

        SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory> create()
                .register(HTTPS_PROTOCOL, sslSocketFactory).register(HTTP_PROTOCOL, new PlainConnectionSocketFactory()).build();

        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);

        connectionManager.setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(Timeout.ofMilliseconds(TIMEOUT)).build());

        RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(Timeout.ofMilliseconds(TIMEOUT)).build();

        HttpClient httpClient = HttpClients.custom().setConnectionManager(connectionManager).setDefaultRequestConfig(requestConfig).build();

        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        RestTemplate restTemplate = new RestTemplate(requestFactory);

        restTemplate.setErrorHandler(new ResponseErrorHandler() {

            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                return response.getStatusCode().is4xxClientError() || response.getStatusCode().is5xxServerError();
            }

            @Override
            public void handleError(ClientHttpResponse response) throws IOException {
                if (response.getStatusCode() == HttpStatus.UNPROCESSABLE_ENTITY) {
                    throw new IOException(IOUtils.toString(response.getBody(), StandardCharsets.UTF_8));
                }
                throw new IOException(String.valueOf(response.getStatusCode().value()));
            }
        });

        // Personalizamos el ObjectMapper para evitar dos problemas comunes:
        //
        // 1. StreamConstraintsException: Jackson tiene un límite por defecto de 20.000.000 caracteres para cadenas JSON, lo que puede provocar
        // errores si la respuesta contiene campos muy grandes (por ejemplo, archivos codificados en Base64). Con StreamReadConstraints aumentamos el
        // límite a 50.000.000 para permitir procesar respuestas más voluminosas.
        //
        // 2. Campos desconocidos en el JSON: al crear un ObjectMapper desde cero, se pierde la configuración por defecto de Spring (que ignora
        // propiedades desconocidas). Por eso añadimos mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false) para evitar errores
        // si el servidor añade nuevos campos que no están en nuestras clases.
        //
        // Finalmente, reemplazamos el MappingJackson2HttpMessageConverter por uno que use este ObjectMapper personalizado, asegurando que
        // RestTemplate aplique estas configuraciones en todas las peticiones

        StreamReadConstraints constraints = StreamReadConstraints.builder().maxStringLength(50_000_000).build();

        JsonFactory factory = JsonFactory.builder().streamReadConstraints(constraints).build();

        ObjectMapper mapper = new ObjectMapper(factory);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(mapper);

        restTemplate.getMessageConverters().removeIf(MappingJackson2HttpMessageConverter.class::isInstance);
        restTemplate.getMessageConverters().add(converter);

        return restTemplate;
    }

}
