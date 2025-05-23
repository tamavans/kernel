package es.gossan.kernel.error.management;

import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public enum GenericErrorEnum implements IClassErrorEnum {

    /**
     * Description: El DTO es nulo
     */
    ERROR_0001("0001", "El DTO es nulo"), //
    /**
     * Description: El campo %s es obligatorio
     */
    ERROR_0002("0002", "El campo %s es obligatorio", FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO), //
    /**
     * Description: El campo %s tiene un valor que no existe
     */
    ERROR_0003("0003", "El campo %s tiene un valor que no existe"), //
    /**
     * Description: Recurso %s con valor %s no encontrado
     */
    ERROR_0004("0004", "Recurso %s con valor %s no encontrado"), //
    /**
     * Description: El valor del campo %s no puede ser menor que 1
     */
    ERROR_0005("0005", "El valor del campo %s no puede ser menor que 1"), //
    /**
     * Description: El campo %s debe tener como mínimo %s caracteres
     */
    ERROR_0006("0006", "El campo %s debe tener como mínimo %s caracteres"), //
    /**
     * Description: El campo %s es demasiado largo (total: %s, máximo %s)
     */
    ERROR_0007("0007", "El campo %s es demasiado largo (total: %s, máximo %s)", FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH), //
    /**
     * Description: El campo %s debe ser mayor que %d
     */
    ERROR_0008("0008", "El campo %s debe ser mayor que %d"), //
    /**
     * Description:
     */
    // ERROR_0009("0009", ""), //
    /**
     * Description: El parámetro %s es nulo
     */
    ERROR_0010("0010", "El parámetro %s es nulo"), //
    /**
     * Description: El parámetro %s debe ser mayor que %d
     */
    ERROR_0011("0011", "El parámetro %s debe ser mayor que %d"), //
    /**
     * Description: El campo %s tiene un valor no válido
     */
    ERROR_0012("0012", "El campo %s tiene un valor no válido", FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALOR_NO_VALIDO), //
    /**
     * Description: El registro ya existe
     */
    ERROR_0013("0013", "El registro ya existe", FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE), //
    /**
     * Description: Registro en uso
     */
    ERROR_0014("0014", "Registro en uso.", FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO), //
    /**
     * Description: Sin permiso
     */
    ERROR_0015("0015", "Sin permiso.", FinalKeyPropertiesEnum.FALTAN_PERMISOS), //

    ;

    private final String code;
    private final String message;
    private final String languageTag;

    private GenericErrorEnum(String code, String message) {
        this.code = code;
        this.message = message;
        this.languageTag = null;
    }

    private GenericErrorEnum(String code, String message, String languageTag) {
        this.code = code;
        this.message = message;
        this.languageTag = languageTag;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return code + ": " + message;
    }

    public String getLanguageTag() {
        return languageTag;
    }
}
