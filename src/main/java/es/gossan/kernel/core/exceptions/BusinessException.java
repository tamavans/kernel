package es.gossan.kernel.core.exceptions;

import java.util.ArrayList;
import java.util.List;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class BusinessException extends BusinessInternalException {

    private static final long serialVersionUID = -5549883214061244281L;
    private final String[] args;

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, String cause)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, String cause) {
        super(message, new Exception(cause));
        args = null;
    }

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, Throwable cause)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        args = null;
    }

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, Throwable th, String... args)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, Throwable th, String... args) {
        super(message, th);
        this.args = args;
    }

    public BusinessException(BusinessErrorCode message, Throwable th, String... args) {
        super(message.getCode(), th);
        this.args = args;
    }

    public BusinessException(BusinessErrorCode message) {
        super(message.getCode());
        args = null;
    }

    public BusinessException(BusinessErrorCode message, String cause) {
        super(message.getCode(), new Exception(cause));
        args = null;
    }

    public BusinessException(BusinessErrorCode message, Throwable cause) {
        super(message.getCode(), cause);
        args = null;
    }

    public BusinessException(List<BusinessErrorCode> messages) {
        super(listBusinessErrorCodeToListString(messages));
        args = null;
    }

    public BusinessException(List<BusinessErrorCode> messages, String cause) {
        super(listBusinessErrorCodeToListString(messages), new Exception(cause));
        args = null;
    }

    public BusinessException(List<BusinessErrorCode> messages, Throwable cause) {
        super(listBusinessErrorCodeToListString(messages), cause);
        args = null;
    }

    private static List<String> listBusinessErrorCodeToListString(List<BusinessErrorCode> messages) {
        List<String> strMessages = new ArrayList<>();

        if (messages != null && !messages.isEmpty()) {
            for (BusinessErrorCode messageLoop : messages) {
                strMessages.add(messageLoop.getCode());
            }
        }

        return strMessages;
    }

    public BusinessException(IClassIdEnum classId, IClassErrorEnum subCode) {
        super(BusinessErrorCode.ERROR_INTERNO.getCode(),
                new Exception(String.join("", classId.getCode(), subCode.getCode(), ": ", subCode.getDescription())));
        args = null;
    }

    public BusinessException(IClassIdEnum classId, IClassErrorEnum subCode, Object... args) {
        super(BusinessErrorCode.ERROR_INTERNO.getCode(),
                new Exception(String.format(String.join("", classId.getCode(), subCode.getCode(), ": ", subCode.getDescription()), args)));
        this.args = null;
    }

    public String[] getArgs() {
        return args;
    }
}