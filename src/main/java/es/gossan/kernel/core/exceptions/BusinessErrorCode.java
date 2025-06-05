package es.gossan.kernel.core.exceptions;

/**
 * Contiene los codigos de error, estos errores estarán recogidos en un propeties.
 */
public enum BusinessErrorCode {
    ERROR_INTERNO("0000001"),

    ILLEGAL_ARGUMENT("0000002"),

    ILLEGAL_EXPRESSION("0000003"),
    /** ERROR EN LA COMuNICACION CON FELIX **/
    ERROR_ALEA_FELIX("0000004"),
    /** ERROR COMUNICACION CLEARPASS **/
    ERROR_CLEARPASS("0000005"),
    /** ERROR COMUNICACION SAGE **/
    ERROR_SAGE("0000006"),

    ERROR_FATAL("0000007"),

    METHOD_UNAVAILABLE("0000008"),

    ;

    private String code;

    private BusinessErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return "COD_" + code;
    }
}
