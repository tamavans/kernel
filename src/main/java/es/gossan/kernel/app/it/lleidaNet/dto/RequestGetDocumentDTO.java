package es.gossan.kernel.app.it.lleidaNet.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RequestGetDocumentDTO extends RequestDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 728316890829140674L;

    /**
     * Identificador de la firma.</br>
     * Este valor es devuelto por el sistema al realizar la llamada a la API START_SIGNATURE.
     */
    @JsonProperty("signature_id")
    private String signatureId;

    /**
     * Grupos de archivos adjuntos al email.</br>
     * Es posible definir grupos de archivos para cada proceso de firma mediante el elemento file de la API START_SIGNATURE, por ejemplo "contratos" o
     * "welcome_pack".
     */
    @JsonProperty("file_group")
    private String fileGroup;

    public RequestGetDocumentDTO() {

    }

    public final String getSignatureId() {
        return signatureId;
    }

    public final void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public String getFileGroup() {
        return fileGroup;
    }

    public void setFileGroup(String fileGroup) {
        this.fileGroup = fileGroup;
    }

}
