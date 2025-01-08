package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DocumentDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2480131030273506983L;

    /**
     * Identificador numérico del proceso de firma.
     */
    @JsonProperty("signature_id")
    private String signatureId;

    /**
     * Elementos que contienen los datos de cada archivo.
     */
    List<FileDTO> file;

    public DocumentDTO() {

    }

    public final String getSignatureId() {
        return signatureId;
    }

    public final void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public final List<FileDTO> getFile() {
        return file;
    }

    public final void setFile(List<FileDTO> file) {
        this.file = file;
    }

}
