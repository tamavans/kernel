package es.gossan.kernel.core.exceptions;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class ApiException extends BusinessInternalException {

    private static final long serialVersionUID = 2879356353177806124L;

    @Deprecated(since = "2024-10-18")
    public ApiException(String message) {
        super(message, null, null);
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage(), exceptionCode(classId, classError), null);
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage(), exceptionCode(classId, classError), args);
    }

}