package es.gossan.kernel.core.exceptions;

public class BusinessInternalException extends Exception {

    private static final long serialVersionUID = 5387889577673218635L;

    public BusinessInternalException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessInternalException(String message) {
        super(message);
    }
}
