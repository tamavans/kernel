package es.gossan.kernel.app.it.verifactu.exceptions;

import es.gossan.kernel.app.it.verifactu.business.TipoAnomaliaEnum;

//TODO Completar
public class TrazabilidadException extends Exception {

    private static final long serialVersionUID = -6719067031177960423L;

    private final TipoAnomaliaEnum tipo;
    private final String detalle;

    public TrazabilidadException(TipoAnomaliaEnum tipo, String detalle) {
        this.tipo = tipo;
        this.detalle = detalle;
    }

    public TipoAnomaliaEnum getTipo() {
        return tipo;
    }

    @Override
    public String getMessage() {
        return tipo.getDescripcion();
    }

    public String getDetalle() {
        return detalle;
    }
}
