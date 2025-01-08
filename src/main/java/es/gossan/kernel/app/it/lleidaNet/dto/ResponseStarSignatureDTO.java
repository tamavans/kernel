package es.gossan.kernel.app.it.lleidaNet.dto;

public class ResponseStarSignatureDTO extends ResponseDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8328930367030566828L;

    private SignatureDTO signature;

    public ResponseStarSignatureDTO() {

    }

    public final SignatureDTO getSignature() {
        return signature;
    }

    public final void setSignature(SignatureDTO signature) {
        this.signature = signature;
    }
}