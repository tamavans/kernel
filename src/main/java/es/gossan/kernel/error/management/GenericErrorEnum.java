package es.gossan.kernel.error.management;

import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public enum GenericErrorEnum implements IClassErrorEnum {

    /**
     * Description: El DTO es nulo
     */
    ERROR_0001("0001", "El DTO es nulo"), //
    /**
     * Description: El campo {0} es obligatorio
     */
    ERROR_0002("0002", FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO), //
    /**
     * Description: El campo {0} tiene un valor que no existe
     */
    ERROR_0003("0003", "El campo {0} tiene un valor que no existe"), //
    /**
     * Description: Recurso {0} con valor {1} no encontrado
     */
    ERROR_0004("0004", "Recurso {0} con valor {1} no encontrado"), //
    /**
     * Description: El valor del campo {0} no puede ser menor que 1
     */
    ERROR_0005("0005", "El valor del campo {0} no puede ser menor que 1"), //
    /**
     * Description: El campo {0} debe tener como mínimo {1} caracteres
     */
    ERROR_0006("0006", "El campo {0} debe tener como mínimo {1} caracteres"), //
    /**
     * Description: El campo {0} es demasiado largo (total: {1}, máximo {2})
     */
    ERROR_0007("0007", FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH), //
    /**
     * Description: El campo {0} debe ser mayor que {1}
     */
    ERROR_0008("0008", "El campo {0} debe ser mayor que {1}"), //
    /**
     * Description:
     */
    // ERROR_0009("0009", ""), //
    /**
     * Description: El parámetro {0} es nulo
     */
    ERROR_0010("0010", "El parámetro {0} es nulo"), //
    /**
     * Description: El parámetro {0} debe ser mayor que {1}
     */
    ERROR_0011("0011", "El parámetro {0} debe ser mayor que {1}"), //
    /**
     * Description: El campo {0} tiene un valor no válido
     */
    ERROR_0012("0012", FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALOR_NO_VALIDO), //
    /**
     * Description: El registro ya existe
     */
    ERROR_0013("0013", FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE), //
    /**
     * Description: Registro en uso
     */
    ERROR_0014("0014", FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO), //
    /**
     * Description: Sin permiso
     */
    ERROR_0015("0015", FinalKeyPropertiesEnum.FALTAN_PERMISOS), //
    /**
     * Description: El parámetro {0} y el parámetro {1} no pueden seleccionarse a la vez
     */
    ERROR_0016("0016", "El campo {0} y el campo {1} no pueden seleccionarse a la vez"), //

    ;

    private final String code;
    private final String message;

    private GenericErrorEnum(String code, String message) {
        this.code = code;
        this.message = message;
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

}
