package es.gossan.kernel.core.exceptions;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class RuleException extends BusinessInternalException {

    private static final long serialVersionUID = 8693805011577139041L;

    public RuleException(String message) {
        super(message, null, null);
    }

    public RuleException(String message, Object... args) {
        super(message, null, args);
    }

    public RuleException(Throwable cause, String message) {
        super(message, cause, null, null);
    }

    public RuleException(Throwable cause, String message, Object... args) {
        super(message, cause, null, args);
    }

    public RuleException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), exceptionCode(classId, classError), null);
    }

    public RuleException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), exceptionCode(classId, classError), args);
    }

    public RuleException(Throwable cause, IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), cause, exceptionCode(classId, classError), null);
    }

    public RuleException(Throwable cause, IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), cause, exceptionCode(classId, classError), args);
    }

}