package es.gossan.kernel.core.exceptions;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class GossanException extends Exception {

    private static final long serialVersionUID = 5387889577673218635L;

    private final String code;
    private final transient Object[] messageArgs;

    public GossanException(String message, Throwable cause, String code, Object[] messageArgs) {
        super(message, cause);

        this.code = code;
        this.messageArgs = messageArgs;
    }

    public GossanException(String message, String code, Object[] messageArgs) {
        super(message);

        this.code = code;
        this.messageArgs = messageArgs;
    }

    /**
     * 
     * @param classId
     *            Objecto con el identificador de la clase que ha generado el error.
     * @param classError
     *            Objecto con información del error generado.
     * @return Cadena de texto formada por la concatennación del número identificador de la clase y el número identificador del error.
     */
    protected static String exceptionCode(IClassIdEnum classId, IClassErrorEnum classError) {
        return String.format("%s%s", classId.getCode(), classError.getCode());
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

    public String getCode() {
        return code;
    }

    public Object[] getMessageArgs() {
        return messageArgs;
    }

    public String getMessage(IUtilsMessages utilsMessages) {
        Objects.requireNonNull(utilsMessages, "utilsMessages");

        if (StringUtils.startsWith(getMessage(), "es.gossan")) {
            Object[] args = null;

            if (getMessageArgs() != null) {
                args = new Object[getMessageArgs().length];

                for (int index = 0; index < getMessageArgs().length; index++) {
                    if (getMessageArgs()[index] instanceof String string) {
                        if (StringUtils.startsWith(string, "es.gossan")) {
                            args[index] = utilsMessages.getMessage(string);
                        } else {
                            args[index] = getMessageArgs()[index];
                        }
                    } else {
                        args[index] = getMessageArgs()[index];
                    }
                }
            }

            return utilsMessages.getMessage(getMessage(), args);
        } else {
            return MessageFormat.format(getMessage(), getMessageArgs());
        }
    }
}
