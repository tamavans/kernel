package es.gossan.kernel.app.it.verifactu.business;

import java.util.Objects;

import es.gossan.common.utils.dto.enums.BaseEnum;

public enum TipoAnomaliaEnum implements BaseEnum<String> {

    INTEGRIDAD_HUELLA("01", "Integridad-huella"),

    INTEGRIDAD_FIRMA("02", "Integridad-firma"),

    INTEGRIDAD_OTROS("03", "Integridad - Otros"),

    TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_ANTERIOR("04",
            "Trazabilidad-cadena-registro - Reg. no primero pero con reg. anterior no anotado o inexistente"),

    TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_POSTERIOR("05",
            "Trazabilidad-cadena-registro - Reg. no último pero con reg. posterior no anotado o inexistente"),

    TRAZABILIDAD_CADENA_REGISTRO_OTROS("06", "Trazabilidad-cadena-registro - Otros"),

    TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_POSTERIOR("07",
            "Trazabilidad-cadena-huella - Huella del reg. no se corresponde con la 'huella del reg. anterior' almacenada en el registro posterior"),

    TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_ANTERIOR("08",
            "Trazabilidad-cadena-huella - Campo 'huella del reg. anterior' no se corresponde con la huella del reg. anterior"),

    TRAZABILIDAD_CADENA_HUELLA_OTROS("09", "Trazabilidad-cadena-huella - Otros"),

    TRAZABILIDAD_CADENA_OTROS("10", "Trazabilidad-cadena - Otros"),

    TRAZABILIDAD_FECHAS_REGISTRO_ANTERIOR("11", "Trazabilidad-fechas - Fecha-hora anterior a la fecha del reg. anterior"),

    TRAZABILIDAD_FECHAS_REGISTRO_POSTERIOR("12", "Trazabilidad-fechas - Fecha-hora posterior a la fecha del reg. posterior"),

    TRAZABILIDAD_FECHAS_FUTURA("13", "Trazabilidad-fechas - Reg. con fecha-hora de generación posterior a la fecha-hora actual del sistema"),

    TRAZABILIDAD_FECHAS_OTROS("14", "Trazabilidad-fechas - Otros"),

    TRAZABILIDAD_OTROS("15", "Trazabilidad - Otros"),

    OTROS("90", "Otros");

    ;

    private String value;
    private String descripcion;

    TipoAnomaliaEnum(String valor, String descripcion) {
        this.value = valor;
        this.descripcion = descripcion;
    }

    @Override
    public String getValue() {
        return value;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static TipoAnomaliaEnum fromValue(String value) {
        for (TipoAnomaliaEnum enumValue : TipoAnomaliaEnum.values()) {
            if (Objects.equals(enumValue.getValue(), value)) {
                return enumValue;
            }
        }
        throw new IllegalArgumentException("Invalid " + TipoAnomaliaEnum.class.getName() + " value: " + value);
    }

}
