package es.gossan.kernel.mq.connector;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.gossan.common.utils.Constantes;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class GossanMQConnector {

    private static final Logger LOGGER = LoggerFactory.getLogger(GossanMQConnector.class);

    private String url;

    private String user;

    private String passwd;

    private RestTemplate restTemplate;

    private String token;

    public GossanMQConnector(String url, String user, String passwd, RestTemplate restTemplate) {
        this.url = url;
        this.user = user;
        this.passwd = passwd;
        this.restTemplate = restTemplate;
    }

    public String urlContextService() {
        return url;
    }

    public HttpHeaders httpHeadersWithToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add(HttpHeaders.AUTHORIZATION, getToken());
        return headers;
    }

    public String getToken() {
        if (StringUtils.isBlank(token)) {
            loginToken();
        } else {
            try {
                Date exp = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(Constantes.Security.Jwt.SECURITY_KEY.getBytes())).build()
                        .parseSignedClaims(token).getPayload().getExpiration();
                Date now = new Date();

                if (now.after(exp)) {
                    loginToken();
                } else {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(exp);
                    gc.add(Calendar.MINUTE, -2);
                    if (now.after(gc.getTime())) {
                        refreshToken();
                    }
                }
            } catch (JwtException jwt) {
                loginToken();
            }
        }
        return token;
    }

    private void refreshToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add(HttpHeaders.AUTHORIZATION, token);
        try {
            String urlRequest = new StringBuilder(url).append("/refresh").toString();
            ResponseEntity<HashMap<String, Object>> responseEntity = restTemplate.exchange(urlRequest, //
                    HttpMethod.GET, //
                    new HttpEntity<Object>(headers), new ParameterizedTypeReference<HashMap<String, Object>>() {
                    });
            if (responseEntity.getBody() != null && responseEntity.getBody().containsKey("token"))
                token = (String) responseEntity.getBody().get("token");
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    private void loginToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        try {
            String urlRequest = new StringBuilder(url).append("/login").toString();

            ResponseEntity<HashMap<String, Object>> responseEntity = restTemplate.exchange(urlRequest, //
                    HttpMethod.POST, //
                    new HttpEntity<RequestLoginUser>(new RequestLoginUser(user, passwd), headers),
                    new ParameterizedTypeReference<HashMap<String, Object>>() {
                    });
            if (responseEntity.getBody() != null && responseEntity.getBody() != null && responseEntity.getBody().containsKey("token"))
                token = (String) responseEntity.getBody().get("token");
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    class RequestLoginUser {

        private String username;
        private String password;

        public RequestLoginUser(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }
    }
}
