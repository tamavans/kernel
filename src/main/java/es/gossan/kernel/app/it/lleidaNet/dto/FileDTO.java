package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FileDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -2869764536616312122L;

    /**
     * Nombre del archivo.
     */
    private String filename;

    /**
     * Contenido del archivo.</br>
     * Codificado en Base64 Encoding with URL and Filename Safe Alphabet (especificación RFC-4648 sección 5).</br>
     * Para archivos que deban ser firmados en la web de firma únicamente se acepta el formato PDF.
     */
    private String content;

    /**
     * Identificador interno único del archivo.
     */
    @JsonProperty("file_id")
    private String fileId;

    /**
     * Opcional.</br>
     * Permite definir las posiciones donde se colocarán las firmas de cada uno de los firmantes, así como el tamaño y la rotación. En caso de
     * trabajar con una configuración definida para un sistema de firma con certificado (con accepted_pki) no será posible definir más de una posición
     * de firma por documento ni más de un firmante en paralelo. Máximo un firmante por nivel.
     */
    @JsonProperty("signature_position")
    private List<SignaturePositionDTO> signaturePosition;

    public FileDTO() {

    }

    public final String getFilename() {
        return filename;
    }

    public final void setFilename(String filename) {
        this.filename = filename;
    }

    public final String getContent() {
        return content;
    }

    public final void setContent(String content) {
        this.content = content;
    }

    public final String getFileId() {
        return fileId;
    }

    public final void setFileId(String fileId) {
        this.fileId = fileId;
    }

    public List<SignaturePositionDTO> getSignaturePosition() {
        return signaturePosition;
    }

    public void setSignaturePosition(List<SignaturePositionDTO> signaturePosition) {
        this.signaturePosition = signaturePosition;
    }

}
