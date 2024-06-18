package es.gossan.kernel.core.exceptions;

import java.util.Collections;
import java.util.List;

public class BusinessInternalException extends Exception {

    private static final long serialVersionUID = 5387889577673218635L;

    private final List<String> messages;

    public BusinessInternalException(String message, Throwable cause) {
        super(message, cause);
        messages = null;
    }

    public BusinessInternalException(String message) {
        super(message);
        messages = null;
    }

    public BusinessInternalException(Throwable cause) {
        super(cause);
        messages = null;
    }

    public BusinessInternalException(List<String> messages) {
        this.messages = messages;
    }

    public BusinessInternalException(List<String> messages, Throwable cause) {
        super(null, cause);
        this.messages = messages;
    }

    @Override
    public String getMessage() {
        if (messages == null || messages.isEmpty()) {
            return super.getMessage();
        } else {
            return messages.toString();
        }
    }

    public List<String> getMessages() {
        if (messages == null) {
            return Collections.singletonList(super.getMessage());
        } else {
            return messages;
        }
    }
}
