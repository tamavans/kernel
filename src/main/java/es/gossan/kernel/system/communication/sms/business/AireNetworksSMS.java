package es.gossan.kernel.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.routing.RoutingSupport;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class AireNetworksSMS implements IProveedorSMS {

    private static final Logger logger = LoggerFactory.getLogger(AireNetworksSMS.class);

    private String urlEnvio; // http://panel.sendingsms.es/lib_sending.ws?url=enviaSMS
    private String urlConsulta;
    private String user;
    private String pass;

    public static class Result {
        private String estado = null;
        private String msg = null;

        public Result() {
        }

        public final String getEstado() {
            return estado;
        }

        public final void setEstado(String estado) {
            this.estado = estado;
        }

        public final String getMsg() {
            return msg;
        }

        public final void setMsg(String msg) {
            this.msg = msg;
        }
    }

    public AireNetworksSMS() {
    }

    public AireNetworksSMS(String user, String pass, String urlEnvio, String urlConsulta) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        List<String> vCreditos = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                /*
                 * No existe documentación para obtener los créditos
                 */
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            } finally {
                if (vBufferedReader != null) {
                    try {
                        vBufferedReader.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }

        return vCreditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException {
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        ClassicHttpResponse vHttpResponse;
        Result vResult;
        Base64 vBase64 = new Base64();
        List<NameValuePair> vParams;
        ObjectMapper vObjectMapper = new ObjectMapper();

        try {
            vObjectMapper.setSerializationInclusion(Include.NON_NULL);
            vObjectMapper.setDateFormat(new SimpleDateFormat("d/M/yyyy")); // Configuración de fecha
            vObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // Manejo de propiedades desconocidas

            vHttpClient = HTTPUtils.client.createClient();

            vHttpPost = new HttpPost(this.urlEnvio);
            vHttpPost.addHeader(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_FORM_URLENCODED);
            vHttpPost.addHeader(HttpHeaders.AUTHORIZATION, "Basic "
                    + new String(vBase64.encode((this.user + ":" + this.pass).getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8).trim());

            vParams = new ArrayList<>(2);
            vParams.add(new BasicNameValuePair("sms", mensaje));
            vParams.add(new BasicNameValuePair("destino", destinatario));

            vHttpPost.setEntity(new UrlEncodedFormEntity(vParams, StandardCharsets.UTF_8));
            vHttpResponse = vHttpClient.executeOpen(RoutingSupport.determineHost(vHttpPost), vHttpPost, null);

            switch (vHttpResponse.getCode()) {
                case 200:
                    vResult = HTTPUtils.client.readResponseOtherEntity(vHttpResponse, vObjectMapper, new TypeReference<Result>() {
                    });

                    logger.info("##### Envio (" + destinatario + "): >> " + vObjectMapper.writeValueAsString(vResult));
                    break;
                case 400:
                    vResult = HTTPUtils.client.readResponseOtherEntity(vHttpResponse, vObjectMapper, new TypeReference<Result>() {
                    });

                    logger.info("##### Envio (" + destinatario + "): >> " + vObjectMapper.writeValueAsString(vResult));

                    throw new RuleException(vResult.msg);
                default:
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, vHttpResponse.toString());
            }
        } catch (GosConnectionException | IOException | HttpException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}
