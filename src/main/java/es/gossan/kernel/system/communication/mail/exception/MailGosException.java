package es.gossan.kernel.system.communication.mail.exception;

import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class MailGosException extends Exception {

    private static final long serialVersionUID = -8648640274681887280L;

    private final String code;

    public MailGosException(String message, Throwable throwable) {
        super(message, throwable);

        code = null;
    }

    public MailGosException(String message) {
        super(message);

        code = null;
    }

    public MailGosException(String message, String code) {
        super(message);
        this.code = code;
    }

    public MailGosException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(ErrorManagement.exceptionMessage(classError));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public MailGosException(IClassIdEnum classId, IClassErrorEnum classError, Object... value) {
        super(ErrorManagement.exceptionMessage(classError, value));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public String getCode() {
        return code;
    }

}
