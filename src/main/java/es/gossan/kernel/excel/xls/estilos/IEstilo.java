package es.gossan.kernel.excel.xls.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

public interface IEstilo {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     */
    HSSFCell aplicarEstilos(HSSFCell celda);
}
