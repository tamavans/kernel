package es.gossan.kernel.core.exceptions;

public class BusinessInternalException extends GossanException {

    private static final long serialVersionUID = 5387889577673218635L;

    public BusinessInternalException(String message, Throwable cause) {
        super(message, cause, null, null);
    }

    public BusinessInternalException(String message) {
        super(message, null, null);
    }

    public BusinessInternalException(String message, Throwable cause, String code, Object[] messageArgs) {
        super(message, cause, code, messageArgs);
    }

    public BusinessInternalException(String message, String code, Object[] messageArgs) {
        super(message, code, messageArgs);
    }

}
