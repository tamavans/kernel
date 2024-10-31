package es.gossan.kernel.excel.estilos;

public final class EstilosConstantes {

    private EstilosConstantes() {
    }

    /**
     * Constante para el tipo de fuente Verdana.
     */
    public static final String TIPO_FUENTE_VERDANA = "Verdana";

    /**
     * Constante para definir el tamaño de fuente.
     */
    public static final short TAMANIO_FUENTE_10 = 0x00C8;

    /**
     * Constante para definir el tamaño de fuente.
     */
    public static final short TAMANIO_FUENTE_12 = 0x00F0;

    /**
     * Constante para definir si la fuente tien subrayado a false.
     */
    public static final byte NON_UNDERLINE = 0x00;

    /**
     * Constante para definir el tipo de desplazamiento a 0.
     */
    public static final short TYPE_OFFSET_0 = 0;

    /**
     * Constante si la fuente esta tachada a false.
     */
    public static final boolean NON_STRIKEOUT = false;

    /**
     * Constante para definir si la fuente es cursiva a false.
     */
    public static final boolean NON_ITALIC = false;

    /**
     * Constante para definir el color de la fuente.
     */
    public static final short COLOR_FUENTE_RGB = 0x001A;

    /**
     * @deprecated ELIMINAR AL ELIMINAR COMPATIBILIDAD CON XLS Constante que define el color rojo pasado por parametro para construir nuestro color
     *             por RGB para la fuente.
     */
    @Deprecated(since = "2.2", forRemoval = true)
    public static final byte COLOR_FUENTE_COMP_ROJO_RBG = (byte) 64;

    /**
     * @deprecated ELIMINAR AL ELIMINAR COMPATIBILIDAD CON XLS Constante que define el verde rojo pasado por parametro para construir nuestro color
     *             por RGB para la fuente.
     */
    @Deprecated(since = "2.2", forRemoval = true)
    public static final byte COLOR_FUENTE_COMP_VERDE_RGB = (byte) 64;

    /**
     * @deprecated ELIMINAR AL ELIMINAR COMPATIBILIDAD CON XLS Constante que define el color azul pasado por parametro para construir nuestro color
     *             por RGB para la fuente.
     */
    @Deprecated(since = "2.2", forRemoval = true)
    public static final byte COLOR_FUENTE_COMP_AZUL_RGB = (byte) 64;

}
