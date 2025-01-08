package es.gossan.kernel.app.it.lleidaNet.dto;

public class ResponseGetDocumentDTO extends ResponseDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 7074794915920624370L;

    /**
     * Elemento que contiene los documentos solicitados.
     */
    private DocumentDTO document;

    public ResponseGetDocumentDTO() {

    }

    public final DocumentDTO getDocument() {
        return document;
    }

    public final void setDocument(DocumentDTO document) {
        this.document = document;
    }

}