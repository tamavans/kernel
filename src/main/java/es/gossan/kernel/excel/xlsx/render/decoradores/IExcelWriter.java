package es.gossan.kernel.excel.xlsx.render.decoradores;

import java.io.ByteArrayOutputStream;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;

public interface IExcelWriter {

    /**
     * Método que rellena una excel un objeto LibroExcel.
     */
    XSSFWorkbook escribeDatos() throws WriterExcelException;

    /**
     * Método que setea la hoja asociada al decorador.
     */
    void establecerHojaTrabajo(HojaExcelDTO hoja);

    /**
     * Método que indica si el libro excel tiene o no plantilla.
     */
    boolean isTemplate();

    /**
     * Devuelve la excel generada como un ByteArrayOutputStream.
     */
    ByteArrayOutputStream obtenerExcel() throws WriterExcelException;
}
