package es.gossan.kernel.core.exceptions;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import es.gossan.kernel.core.utils.IUtilsMessages;

public class BusinessException extends BusinessInternalException {

    private static final long serialVersionUID = -5549883214061244281L;

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, String cause)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, String cause) {
        super(message, new Exception(cause), null, null);
    }

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, Throwable cause)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, Throwable cause) {
        super(message, cause, null, null);
    }

    /**
     * @deprecated Use {@link BusinessException(BusinessErrorCode message, Throwable th, Object... args)}
     * @param message
     *            Code del BusinessErrorCode.ERROR_INTERNO
     */
    @Deprecated
    public BusinessException(String message, Throwable th, Object... args) {
        super(message, th, null, args);
    }

    public BusinessException(BusinessErrorCode message, Throwable th, Object... args) {
        super(message.getCode(), th, null, args);
    }

    public BusinessException(BusinessErrorCode message) {
        super(message.getCode(), null, null);
    }

    public BusinessException(BusinessErrorCode message, String cause) {
        super(message.getCode(), new Exception(cause), null, null);
    }

    public BusinessException(BusinessErrorCode message, Throwable cause) {
        super(message.getCode(), cause, null, null);
    }

    @Override
    public String getMessage(IUtilsMessages utilsMessages) {
        Objects.requireNonNull(utilsMessages, "utilsMessages");

        if (StringUtils.startsWith(getMessage(), "COD_")) {
            return utilsMessages.getError(getMessage(), getMessageArgs());
        } else {
            return utilsMessages.getError(BusinessErrorCode.ERROR_INTERNO.getCode());
        }
    }
}