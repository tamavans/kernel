package es.gossan.kernel.excel.xlsx.render.decoradores;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import es.gossan.kernel.excel.exception.WriterExcelException;

public class DecoradorExcelGrafica extends DecoradorExcelWriter {

    @Override
    public XSSFWorkbook escribeDatos() throws WriterExcelException {
        XSSFWorkbook libro = super.escribeDatos();
        if (this.getHoja() != null && this.getHoja().getNombre() != null && libro != null) {
            XSSFSheet hojaExce = libro.getSheet(this.getHoja().getNombre());
            // sin cuadricula.
            hojaExce.setDisplayGridlines(false);
        }
        return libro;
    }

}
