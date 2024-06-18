package es.gossan.kernel.core.exceptions;

import java.util.List;

public class RuleException extends BusinessInternalException {

    private static final long serialVersionUID = 8693805011577139041L;

    public RuleException(String message, Throwable cause) {
        super(message, cause);
    }

    public RuleException(String message) {
        super(message);
    }

    public RuleException(List<String> messages) {
        super(messages);
    }

    public RuleException(List<String> messages, String cause) {
        super(messages, new Exception(cause));
    }

    public RuleException(List<String> messages, Throwable cause) {
        super(messages, cause);
    }
}