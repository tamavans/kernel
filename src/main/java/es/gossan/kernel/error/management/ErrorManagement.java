package es.gossan.kernel.error.management;

public class ErrorManagement {

    private ErrorManagement() {
    }

    public static final String exceptionMessage(String error) {
        return error;
    }

    public static final String exceptionMessage(String error, String field) {

        return String.format(error, field);
    }

    public static final String exceptionMessage(String error, String field, String value) {

        return String.format(error, field, value);
    }

    public static final String exceptionMessage(IClassErrorEnum classError) {
        return classError.getDescription();
    }

    public static final String exceptionMessage(IClassErrorEnum classError, Object... value) {

        return String.format(classError.getDescription(), value);
    }

    public static final String exceptionCode(IClassIdEnum classId, IClassErrorEnum classError) {
        return String.format("%s%s", classId.getCode(), classError.getCode());
    }
}
