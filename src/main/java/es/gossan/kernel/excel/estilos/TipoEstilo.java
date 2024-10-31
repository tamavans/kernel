package es.gossan.kernel.excel.estilos;

import java.io.Serializable;

public enum TipoEstilo implements Serializable {

    /**
     * Estilo Cabecera, fondo Gris, fuente en blanco en mayusculas,Verdana 12.
     */
    CABECERA,
    /**
     * Verdana 10, color azul, con borde simple a la celda.
     */
    DATOS,
    /**
     * Con alineación izquierda
     */
    DATOS_IZQ,
    /**
     * Igual que datos pero aplicandole formato de fecha al valor.
     */
    DATOS_FECHA,
    /**
     * Igual que datos pero aplicandole formato numérico entero.
     */
    DATOS_NUMERICOS,
    /**
     * Igual que datos pero aplicandole formato numérico decimal.
     */
    DATOS_NUMERICOS_DECIMAL,
    /**
     * Celda en blanco
     */
    EMPTY,
    /**
     * Celda en blanco con borde simple.
     */
    EMPTY_DATOS,
    /**
     * Estilo por defecto para todas las celdas,Alineacion centrada del texto,texto ajustado al tamaño de la columna,verdana 12, color azul
     */
    ESTILO_BASE,
    /**
     * Se aplica formato de fecha a la celda.
     */
    FECHA,
    /**
     * Se le aplica estilo para contener una imagen a la celda.
     */
    IMAGEN;

}
