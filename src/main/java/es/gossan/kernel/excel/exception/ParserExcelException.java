package es.gossan.kernel.excel.exception;

public class ParserExcelException extends ExcelException {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8916238809293150267L;

    /**
     * Pasamos el mensaje de error y la causa.
     * 
     * @param message
     * @param cause
     */
    public ParserExcelException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Pasmos el mensaje de error.
     * 
     * @param message
     */
    public ParserExcelException(String message) {
        super(message);
    }
}
