package es.gossan.kernel.excel.xlsx.render;

import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;
import es.gossan.kernel.excel.xlsx.render.decoradores.DecoradorExcelWriter;

public interface IExcelWriterFactoria {
    /**
     * Método que obtiene la instancia de un Writer a partir de la factoria, en base al tipo de hoja excel.
     * 
     * @param hoja
     * @return DecoradorExcelWriter
     */
    DecoradorExcelWriter obtenerWriter(HojaExcelDTO hoja) throws WriterExcelException;
}
