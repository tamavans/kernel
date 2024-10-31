package es.gossan.kernel.excel.xlsx.render.decoradores;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;

public class ExcelWriter implements IExcelWriter {

    private LibroExcelDTO libro;
    private XSSFWorkbook wb;

    public ExcelWriter(LibroExcelDTO libro) {
        this.libro = libro;
    }

    public XSSFWorkbook escribeDatos() throws WriterExcelException {
        // Pintamos la excel en función de si lleva plantilla o no.
        try {
            if (isTemplate()) {
                wb = new XSSFWorkbook(obtenerPlantilla());
            } else {
                wb = new XSSFWorkbook();
            }
            return wb;
        } catch (IOException e) {
            throw new WriterExcelException(e.getMessage(), e);
        }
    }

    public void establecerHojaTrabajo(HojaExcelDTO hoja) {
        // La implementación de este método tiene que estar vacia.
    }

    public boolean isTemplate() {
        return libro.isTemplate();
    }

    public ByteArrayOutputStream obtenerExcel() throws WriterExcelException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        if (this.getWb() != null) {
            try {
                this.getWb().write(result);
            } catch (IOException e) {
                throw new WriterExcelException(e.getMessage(), e);
            }
        }
        return result;
    }

    /**
     * Obtiene la plantilla Excel para usarla como base en la generación del informe.
     */
    private InputStream obtenerPlantilla() {
        InputStream is = this.getClass().getResourceAsStream(this.libro.getUrl());
        if (is == null) {
            is = this.getClass().getClassLoader().getResourceAsStream(this.libro.getUrl());
            if (is == null) {
                is = Thread.currentThread().getContextClassLoader().getResourceAsStream(this.libro.getUrl());
            }
        }
        return is;
    }

    public XSSFWorkbook getWb() {
        return wb;
    }

    public void setWb(XSSFWorkbook wb) {
        this.wb = wb;
    }

    public LibroExcelDTO getLibro() {
        return libro;
    }

    public void setLibro(LibroExcelDTO libro) {
        this.libro = libro;
    }

}
