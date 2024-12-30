package es.gossan.kernel.app.bi.facturacion.business;

public enum CodigosDesaplicado {

    IMPORTE_CERO(10, "Importe a cero"),

    INCORRIENTE(11, "Incorriente"),

    NO_DOMICILIADO_OCC(12, "No domiciliado o cuenta cancelada"),

    OFICINA_INEXISTENTE(13, "Oficina domiciliataria inexistente"),

    CUENTA_BLQ(14, "Cuenta bloqueada "),

    ORDEN_CLIENTE_OTROS(15, "Por orden del cliente: error o baja en la domiciliación"),

    ORDEN_CLIENTE_DISCONFORMIDAD(16, "Por orden del cliente: disconformidad con el importe"),

    ADEUDO_DUPLICADO_FDATOS(17, "Adeudo duplicado, indebido, erróneo o faltan datos"),

    SIN_UTILIZAR(18, "Sin utilizar"),

    IBAN_INCORRECTO(19, "IBAN Incorrecto"),

    NO_ADMITE_ADEUDO_DIRECTO(20, "La Cuenta no admite Adeudos directos"),

    DEUDOR_FALLECIDO(21, "Deudor Fallecido"),

    CLIENTE_RAZON_NO_ESP(22, "Por El cliente razón no especificada."),

    ENTIDAD_RAZON_NO_ESP(23, "Por la Entidad del cliente razón o especificada"),

    BIC_INCORRECTO(24, "BIC Incorrecto"),

    SERVICIOS_ESPECIFICOS(25, "Servicios específicos ofrecidos por la entidad del deudor"),

    RAZONES_REGULATORIAS(26, "Razones Regulatorias.  Faltan identificación o cuenta del deudor.  Falta Nombre o Dirección del deudor o acreedor."),

    OPERACION_NO_CONFORME(27, "Operación autorizada no conforme"),

    COD_OPERACION_INCORRECTO(28, "Código de operación incorrecto."),

    TITULAR_NO_DEUDOR(29, "Titular de la cuenta de cargo no coincide con el deudor"),

    MANDATO(30, "Mandato no valido, inexistente o faltan datos"),

    FORMATO(31, "Formato no válido"),

    MOTIVO_NO_ESPECIFICADO(32, "Motivo no especificado");

    private long codigo = 1;
    private String descripcion = null;

    private CodigosDesaplicado(long codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    /**
     * @return the codigo
     */
    public long getCodigo() {
        return codigo;
    }

    /**
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

}
