package es.gossan.kernel.app.it.lleidaNet.dto;

public class RequestGetListConfigDTO extends RequestDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -1366812639251193125L;

    /**
     * Definición de los datos del proceso de firma.
     */
    private SignatureDTO signature;

    public RequestGetListConfigDTO() {

    }

    public final SignatureDTO getSignature() {
        return signature;
    }

    public final void setSignature(SignatureDTO signature) {
        this.signature = signature;
    }

}
