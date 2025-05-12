package es.gossan.kernel.core.exceptions;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class RuleException extends BusinessInternalException {

    private static final long serialVersionUID = 8693805011577139041L;

    private final String code;
    private final transient Object[] messageArgs;

    public RuleException(String message) {
        super(message);

        code = null;
        messageArgs = null;
    }

    public RuleException(String message, Throwable cause) {
        super(message, cause);

        code = null;
        messageArgs = null;
    }

    public RuleException(List<String> messages) {
        super(messages);

        code = null;
        messageArgs = null;
    }

    public RuleException(List<String> messages, Throwable cause) {
        super(messages, cause);

        code = null;
        messageArgs = null;
    }

    public RuleException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getLanguageTag());

        code = exceptionCode(classId, classError);
        messageArgs = null;
    }

    public RuleException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getLanguageTag());

        code = exceptionCode(classId, classError);
        messageArgs = args;
    }

    public RuleException(Throwable cause, IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getLanguageTag(), cause);

        code = exceptionCode(classId, classError);
        messageArgs = null;
    }

    public RuleException(Throwable cause, IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getLanguageTag(), cause);

        code = exceptionCode(classId, classError);
        messageArgs = args;
    }

    /**
     * 
     * @param classId
     *            Objecto con el identificador de la clase que ha generado el error.
     * @param classError
     *            Objecto con información del error generado.
     * @return Cadena de texto formada por la concatennación del número identificador de la clase y el número identificador del error.
     */
    private String exceptionCode(IClassIdEnum classId, IClassErrorEnum classError) {
        return String.format("%s%s", classId.getCode(), classError.getCode());
    }

    public String getCode() {
        return code;
    }

    public Object[] getMessageArgs() {
        return messageArgs;
    }

    @Override
    public String toString() {
        String message = super.toString();

        if (messageArgs != null && messageArgs.length > 0)
            message += " ## args: " + Arrays.toString(messageArgs);

        if (code != null)
            message += " ## code: " + code;

        return message;
    }

    public String getMessageLocale(IUtilsMessages utilsMessages) {
        Objects.requireNonNull(utilsMessages, "utilsMessages");

        if (StringUtils.isBlank(getMessage()) || !StringUtils.startsWith(getMessage(), "es.gossan")) {
            return getMessage();
        } else {
            Object[] args = null;

            if (messageArgs != null) {
                args = new Object[getMessageArgs().length];

                for (int index = 0; index < messageArgs.length; index++) {
                    if (messageArgs[index] instanceof String string) {
                        if (StringUtils.startsWith(string, "es.gossan")) {
                            args[index] = utilsMessages.getMessage(string);
                        } else {
                            args[index] = messageArgs[index];
                        }
                    } else {
                        args[index] = messageArgs[index];
                    }
                }
            }

            return utilsMessages.getMessage(getMessage(), args);
        }
    }
}