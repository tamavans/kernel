package es.gossan.kernel.error.management;

public enum GenericErrorEnum implements IClassErrorEnum {

    /**
     * Description: El DTO es nulo
     */
    ERROR_0001("0001", "El DTO es nulo"), //
    /**
     * Description: El campo %s es obligatorio
     */
    ERROR_0002("0002", "El campo %s es obligatorio"), //
    /**
     * Description: El campo %s tiene un valor que no existe
     */
    ERROR_0003("0003", "El campo %s tiene un valor que no existe"), //
    /**
     * Description: Recurso %s no encontrado
     */
    ERROR_0004("0004", "Recurso %s no encontrado"), //
    /**
     * Description: El valor del campo %s no puede ser menor que 1
     */
    ERROR_0005("0005", "El valor del campo %s no puede ser menor que 1"), //
    /**
     * Description: El campo %s debe tener como mínimo %s caracteres
     */
    ERROR_0006("0006", "El campo %s debe tener como mínimo %s caracteres"), //
    /**
     * Description: El campo %s debe tener como máximo %s caracteres
     */
    ERROR_0007("0007", "El campo %s debe tener como máximo %s caracteres"), //
    /**
     * Description: El campo %s debe ser mayor que %d
     */
    ERROR_0008("0008", "El campo %s debe ser mayor que %d"), //
    /**
     * Description: Recurso %s con valor %s no encontrado
     */
    ERROR_0009("0009", "Recurso %s con valor %s no encontrado"), //
    /**
     * Description: El parámetro %s es nulo
     */
    ERROR_0010("0010", "El parámetro %s es nulo"), //
    /**
     * Description: El parámetro %s debe ser mayor que %d
     */
    ERROR_0011("0011", "El parámetro %s debe ser mayor que %d"), //
    /**
     * Description: El campo %s tiene un valor no válido: %d
     */
    ERROR_0012("0012", "El campo %s tiene un valor no válido: %d"), //

    ;

    private final String code;
    private final String description;

    private GenericErrorEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return code + ": " + description;
    }
}
