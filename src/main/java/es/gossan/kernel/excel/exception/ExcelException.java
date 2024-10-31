package es.gossan.kernel.excel.exception;

public class ExcelException extends Exception {

    /**
     * UID
     */
    private static final long serialVersionUID = 8099558552204092486L;

    /**
     * Crea una excepción a partir del mensaje de error.
     * 
     * @param message
     *            Mensaje de error.
     */
    public ExcelException(String message) {
        super(message);
    }

    /**
     * Constructor que recibe como parametros el mensaje y la excepción. Encapsula la excepción.
     * 
     * @param message
     *            mensaje.
     * @param cause
     *            excepción.
     */
    public ExcelException(String message, Throwable cause) {
        super(message, cause);
    }
}
