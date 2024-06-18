package es.gossan.kernel.core.exceptions;

import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class ApiException extends BusinessInternalException {

    private static final long serialVersionUID = 2879356353177806124L;

    private final String code;

    public ApiException(String message, Throwable throwable) {
        super(message, throwable);

        code = null;
    }

    public ApiException(String message) {
        super(message);

        code = null;
    }

    public ApiException(String message, String code) {
        super(message);
        this.code = code;
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(ErrorManagement.exceptionMessage(classError));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError, Object... value) {
        super(ErrorManagement.exceptionMessage(classError, value));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public String getCode() {
        return code;
    }
}