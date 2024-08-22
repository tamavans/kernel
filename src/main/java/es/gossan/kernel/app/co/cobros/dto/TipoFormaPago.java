package es.gossan.kernel.app.co.cobros.dto;

public enum TipoFormaPago {
    BANCO(1), COBRADOR(2);
    private long value;

    private TipoFormaPago(long value) {
        this.value = value;
    }

    public long getValue() {
        return value;
    }
}
