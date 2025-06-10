package es.gossan.kernel.core.exceptions;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class ApiMailException extends GossanException {

    private static final long serialVersionUID = -1028584128426139719L;

    public ApiMailException(String message, Throwable throwable) {
        super(message, throwable, null, null);
    }

    public ApiMailException(String message) {
        super(message, null, null);
    }

    public ApiMailException(String message, String code) {
        super(message, code, null);
    }

    public ApiMailException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), exceptionCode(classId, classError), null);
    }

    public ApiMailException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), exceptionCode(classId, classError), args);
    }

}
