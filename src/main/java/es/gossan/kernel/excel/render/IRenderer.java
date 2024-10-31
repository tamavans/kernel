package es.gossan.kernel.excel.render;

import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;

public interface IRenderer {
    /**
     * Método que genera una excel a partir de un objeto LibroExcel.
     * 
     * @param libro
     * @return InputStream
     * @throws WriterExcelException
     */
    byte[] generarExcel(LibroExcelDTO libro) throws WriterExcelException;

}
