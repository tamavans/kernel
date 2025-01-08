package es.gossan.kernel.app.it.lleidaNet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RequestStarSignatureDTO extends RequestDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5936762567564739033L;

    /**
     * Referencia de la petición.
     */
    @JsonProperty("request_id")
    private String requestId;

    /**
     * Definición de los datos del proceso de firma.
     */
    private SignatureDTO signature;

    public RequestStarSignatureDTO() {

    }

    public final String getRequestId() {
        return requestId;
    }

    public final void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public final SignatureDTO getSignature() {
        return signature;
    }

    public final void setSignature(SignatureDTO signature) {
        this.signature = signature;
    }

}
