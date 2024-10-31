package es.gossan.kernel.excel.xlsx.render.decoradores;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import es.gossan.kernel.excel.exception.WriterExcelException;

public class DecoradorExcelResultados extends DecoradorExcelWriter {

    @Override
    public XSSFWorkbook escribeDatos() throws WriterExcelException {
        XSSFWorkbook libro = super.escribeDatos();
        if (this.getHoja() != null //
                && this.getHoja().getNombre() != null //
                && libro != null //
                && libro.getSheet(this.getHoja().getNombre()) != null //
                && libro.getSheet(this.getHoja().getNombre()).getRow(0) != null) {

            XSSFSheet hojaExce = libro.getSheet(this.getHoja().getNombre());
            XSSFRow fila = hojaExce.getRow(0);
            // Equivale a un alto de 60 desde la Excel.
            fila.setHeight((short) 540);
        }

        return libro;
    }
}
