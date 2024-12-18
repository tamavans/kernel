package es.gossan.kernel.core.exceptions;

/**
 * Contine los codigos de error, estos errores estarán recogidos en un propeties.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum BusinessErrorCode {
    ERROR_INTERNO("COD_0000001"),

    ILLEGAL_ARGUMENT("COD_0000002"),

    ILLEGAL_EXPRESSION("COD_0000003"),
    /** ERROR EN LA COMuNICACION CON FELIX **/
    ERROR_ALEA_FELIX("COD_0000004"),
    /** ERROR COMUNICACION CLEARPASS **/
    ERROR_CLEARPASS("COD_0000005"),
    /** ERROR COMUNICACION SAGE **/
    ERROR_SAGE("COD_0000006"),

    ERROR_FATAL("COD_0000007"),

    METHOD_UNAVAILABLE("COD_0000008"),

    ;

    private String code;

    private BusinessErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
