package es.gossan.kernel.core.mail.dto;

import java.io.Serializable;

public class FacturaMailLogDTO implements Serializable {

    private static final long serialVersionUID = -6651496889505692037L;

    private Long codFactura;
    private String numFactura;
    private Long codCliente;
    private String email;
    private String errorDetail;

    public FacturaMailLogDTO(Long codFactura, String numFactura, Long codCliente, String email, String errorDetail) {
        super();
        this.codFactura = codFactura;
        this.numFactura = numFactura;
        this.codCliente = codCliente;
        this.email = email;
        this.errorDetail = errorDetail;
    }

    public Long getCodFactura() {
        return codFactura;
    }

    public void setCodFactura(Long codFactura) {
        this.codFactura = codFactura;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }
}