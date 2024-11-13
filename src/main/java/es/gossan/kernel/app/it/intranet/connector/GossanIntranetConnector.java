package es.gossan.kernel.app.it.intranet.connector;

import org.apache.hc.core5.http.ContentType;
import org.springframework.http.HttpHeaders;
import org.springframework.util.MultiValueMap;

public class GossanIntranetConnector {

    private static final String HEADER_TOKEN_ID = "token_id";

    private final String url;
    private final String token;
    private final String datasource;

    public GossanIntranetConnector(String url, String token, String datasource) {
        this.url = url;
        this.token = token;
        this.datasource = datasource;
    }

    public MultiValueMap<String, String> header() {
        MultiValueMap<String, String> header = new HttpHeaders();
        header.add(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.add(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.add(HEADER_TOKEN_ID, this.token);
        return header;
    }

    public String urlService() {
        return this.url;
    }

    public String datasourceService() {
        return this.datasource;
    }
}
