package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResponseDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -5840033020528416316L;

    /**
     * Es el código de estado que indica el resultado de la petición.
     */
    private String code;
    /**
     * Es la descripción del código de estado de la petición.
     */
    private String status;

    /**
     * Tipo de petición. Para más información, consulte las API disponibles para el servicio Click&Sign.
     */
    private String request;

    /**
     * Referencia de la petición.</br>
     * En caso que se especifique en la llamada a la API, se devolverá el mismo valor, en caso contrario el sistema generará una referencia interna.
     */
    @JsonProperty("request_id")
    private String requestId;

    public ResponseDTO() {

    }

    public final String getCode() {
        return code;
    }

    public final void setCode(String code) {
        this.code = code;
    }

    public final String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        this.status = status;
    }

    public final String getRequest() {
        return request;
    }

    public final void setRequest(String request) {
        this.request = request;
    }

    public final String getRequestId() {
        return requestId;
    }

    public final void setRequestId(String requestId) {
        this.requestId = requestId;
    }

}
