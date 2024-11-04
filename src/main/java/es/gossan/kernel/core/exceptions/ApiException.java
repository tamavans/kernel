package es.gossan.kernel.core.exceptions;

import java.util.Arrays;

import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

public class ApiException extends BusinessInternalException {

    private static final long serialVersionUID = 2879356353177806124L;

    private final String code;
    private final transient Object[] messageArgs;

    @Deprecated(forRemoval = true, since = "2024-10-18")
    public ApiException(String message) {
        super(message);

        code = null;
        messageArgs = null;
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError) {
        super(classError.getMessage());

        code = exceptionCode(classId, classError);
        messageArgs = null;
    }

    public ApiException(IClassIdEnum classId, IClassErrorEnum classError, Object... args) {
        super(classError.getMessage());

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
}