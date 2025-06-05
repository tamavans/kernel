package es.gossan.kernel.system.communication.mail.exception;

import es.gossan.kernel.core.exceptions.GossanException;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class MailGosException extends GossanException {

    private static final long serialVersionUID = -8648640274681887280L;

    public MailGosException(String message, Throwable throwable) {
        super(message, throwable, null, null);
    }

    public MailGosException(String message) {
        super(message, null, null);
    }

    public MailGosException(String message, String code) {
        super(message, code, null);
    }

    public MailGosException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), exceptionCode(classId, classError), null);
    }

    public MailGosException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), exceptionCode(classId, classError), args);
    }

}
