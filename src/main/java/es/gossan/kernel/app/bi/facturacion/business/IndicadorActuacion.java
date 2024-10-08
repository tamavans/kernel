package es.gossan.kernel.app.bi.facturacion.business;

/**
 * Para el abonado es vital, para el cliente no tiene uso.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum IndicadorActuacion {
    // ABONADO
    BAJA_ABONADO(2),

    REHABILITAR_ABONADO_SIN_ALTA(3),

    REHABILITAR_ABONADO_CON_ALTA(4),

    ALTA_ABONADO(1),

    ANULAR_BAJA_ABONADO(0),

    FACTURACION_NORMAL(0),

    // CLIENTES
    ALTA_CLIENTE(2);

    private int value;

    private IndicadorActuacion(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
