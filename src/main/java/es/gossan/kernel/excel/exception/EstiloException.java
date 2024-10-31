package es.gossan.kernel.excel.exception;

public class EstiloException extends Exception {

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
    public EstiloException(String message) {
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
    public EstiloException(String message, Throwable cause) {
        super(message, cause);
    }
}
