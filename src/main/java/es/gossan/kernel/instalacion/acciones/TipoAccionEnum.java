package es.gossan.kernel.instalacion.acciones;

public enum TipoAccionEnum {
    ALTA(1), BAJA(2), BAJA_CON_DEUDA(3), BAJA_SIN_DEUDA(4);

    private int valor;

    private TipoAccionEnum(int i) {
        valor = i;
    }

    public int getValor() {
        return valor;
    }
}
