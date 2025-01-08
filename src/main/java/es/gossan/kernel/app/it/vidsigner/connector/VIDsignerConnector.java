package es.gossan.kernel.app.it.vidsigner.connector;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.it.rest.client.ApiException;
import es.gossan.it.vidsigner.client.api.TokenApi;
import es.gossan.it.vidsigner.client.model.TokenRequestDTO;
import es.gossan.it.vidsigner.client.model.TokenResponseDTO;

public class VIDsignerConnector implements Serializable {

    private static final long serialVersionUID = -5058008891691029903L;

    String url;
    String clientId;
    String clientSecret;
    String username;
    String password;

    private TokenResponseDTO tokenResponse = null;
    private long expirationTimeMillis;

    public VIDsignerConnector(String url, String username, String password, String clientId, String clientSecret) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public TokenResponseDTO login() throws BusinessException {
        if (isExpired())
            doLogin();

        return tokenResponse;
    }

    private boolean isExpired() {
        return tokenResponse == null || expirationTimeMillis < System.currentTimeMillis();
    }

    private void doLogin() throws BusinessException {
        try {
            TokenApi tokenApi = new TokenApi();

            tokenApi.getApiClient().setUserAgent("gossan-gosbilling");
            tokenApi.getApiClient().setDebugging(true);

            tokenApi.getApiClient().setBasePath(url);

            tokenApi.getApiClient().setUsername(clientId);
            tokenApi.getApiClient().setPassword(clientSecret);

            TokenRequestDTO tokenRequest = new TokenRequestDTO();
            tokenRequest.setGrantType("password");
            tokenRequest.setScope("subscription");
            tokenRequest.setUsername(username);
            tokenRequest.setPassword(password);

            tokenResponse = tokenApi.tokenPost(tokenRequest);

            // Establecemos el tiempo de expiración un minuto antes
            expirationTimeMillis = System.currentTimeMillis() + Integer.parseInt(tokenResponse.getExpiresIn()) * 1000 - 60000;
        } catch (ApiException apiEx) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, apiEx);
        }
    }

    public String getUrl() {
        return url;
    }
}
