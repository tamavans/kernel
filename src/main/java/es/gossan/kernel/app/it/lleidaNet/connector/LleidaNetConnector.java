package es.gossan.kernel.app.it.lleidaNet.connector;

import java.util.Collections;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

public class LleidaNetConnector {

    private final String url;
    private final String user;
    private final String password;

    public LleidaNetConnector(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public HttpHeaders header() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }

    public String urlService() {
        return this.url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
