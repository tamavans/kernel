/**
 * 
 */
package es.gossan.kernel.excel.parser;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.excel.dto.CeldaExcelDTO;
import es.gossan.kernel.excel.dto.FilaExcelDTO;
import es.gossan.kernel.excel.estilos.TipoEstilo;

public enum ParserUtils {
    /**
     * intancia.
     */
    instance;

    /**
     * Crea una fila con una celda vacia y la devuelve como parametro de salida.
     * 
     * @return FilaExcel
     */
    public FilaExcelDTO crearFilaVacia() {
        final FilaExcelDTO filaVacia = new FilaExcelDTO();
        CeldaExcelDTO celdaVacia = new CeldaExcelDTO(null, TipoEstilo.EMPTY);
        filaVacia.addCelda(celdaVacia);
        return filaVacia;
    }

    /**
     * insetar una celda con estilo genérico de tipo texto
     * 
     * @param fila
     * @param value
     */
    public void insertarCelda(FilaExcelDTO fila, String value) {
        insertarCelda(fila, value, null);
    }

    /**
     * inserta una celda con estilo genérico
     * 
     * @param fila
     * @param value
     */
    public void insertarCelda(FilaExcelDTO fila, Object value) {
        if (value instanceof BasicDTO) {
            insertarCelda(fila, ((BasicDTO) value).getName());
        } else {
            insertarCelda(fila, value, null);
        }
    }

    /**
     * Insertar celda de texto
     * 
     * @param fila
     * @param value
     * @param tipo
     */
    public void insertarCelda(FilaExcelDTO fila, String value, TipoEstilo tipo) {
        if (!StringUtils.isEmpty(value)) {
            fila.addCelda(new CeldaExcelDTO(value, tipo));
        } else {
            fila.addCelda(new CeldaExcelDTO(null, TipoEstilo.EMPTY_DATOS));
        }
    }

    /**
     * insertar celda.
     * 
     * @param fila
     *            fila
     * @param value
     *            valor
     * @param tipo
     *            tipo de estilo a aplicar
     */
    public void insertarCelda(FilaExcelDTO fila, Object value, TipoEstilo tipo) {
        if (value != null) {
            fila.addCelda(new CeldaExcelDTO(value, tipo));
        } else {
            fila.addCelda(new CeldaExcelDTO(null, TipoEstilo.EMPTY_DATOS));
        }
    }

}
