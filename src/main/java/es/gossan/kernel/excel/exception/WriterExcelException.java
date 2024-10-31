package es.gossan.kernel.excel.exception;

public class WriterExcelException extends ExcelException {

    /**
     * Constructor que recibe como parametros el mensaje y la excepción.
     * 
     * @param message
     * @param cause
     */
    public WriterExcelException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Crea una excepción a partir del mensaje de error.
     * 
     * @param message
     * @param cause
     */
    public WriterExcelException(String message) {
        super(message);
    }

    /**
     * Atributo serialVersionUID.
     */
    private static final long serialVersionUID = 5153101792073916310L;
}
