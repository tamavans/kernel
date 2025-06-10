package es.gossan.kernel.core.exceptions;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class BusinessMailException extends GossanException {

    private static final long serialVersionUID = -8648640274681887280L;

    public BusinessMailException(String message, Throwable throwable) {
        super(message, throwable, null, null);
    }

    public BusinessMailException(String message) {
        super(message, null, null);
    }

    public BusinessMailException(String message, String code) {
        super(message, code, null);
    }

    public BusinessMailException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), exceptionCode(classId, classError), null);
    }

    public BusinessMailException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), exceptionCode(classId, classError), args);
    }

}
