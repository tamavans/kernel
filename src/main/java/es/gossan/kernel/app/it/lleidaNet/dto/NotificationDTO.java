package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NotificationDTO implements Serializable {

    private static final long serialVersionUID = 4686256275780213590L;

    /**
     * Identificador de la firma.</br>
     * Este valor es devuelto por el sistema al realizar la llamada a la API START_SIGNATURE.
     */
    @JsonProperty("signature_id")
    private String signatureId;

    /**
     * Referencia del proceso de firma.</br>
     * Este valor es enviado al realizar la llamada a la API START_SIGNATURE.
     */
    @JsonProperty("contract_id")
    private String contractId;

    /**
     * Estado de firma.</br>
     * Los valores permitidos para este parámetro están definidos en la tabla de estados de firma.
     */
    String status;

    public NotificationDTO() {

    }

    public final String getSignatureId() {
        return signatureId;
    }

    public final void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public final String getContractId() {
        return contractId;
    }

    public final void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public final String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        this.status = status;
    }
}
