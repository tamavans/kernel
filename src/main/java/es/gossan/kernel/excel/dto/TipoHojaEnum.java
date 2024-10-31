package es.gossan.kernel.excel.dto;

import java.io.Serializable;

public enum TipoHojaEnum implements Serializable {

    /**
     * Tipo de hoja para graficas en una excel.
     */
    DECORADOR_GRAFICA,
    /**
     * Tipo de hoja que muestra los filtros seleccionados por el usuario en una busqueda.
     */
    DECORADOR_FILTRO,
    /**
     * Tipo de hoja que pinta todos los resultados obtenidos en una busqueda en pantalla.
     */
    DECORADOR_RESULTADOS;

}
