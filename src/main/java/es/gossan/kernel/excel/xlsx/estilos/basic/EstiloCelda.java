package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFont;

import es.gossan.kernel.excel.estilos.EstilosConstantes;
import es.gossan.kernel.excel.xlsx.estilos.IEstilo;

public class EstiloCelda implements IEstilo {

    public XSSFCell aplicarEstilos(XSSFCell celda) {
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFFont fuentePrincipal = buscarFuenteEnWorkBook(celda);

        if (fuentePrincipal == null) {
            crearFuenteBase(celda);
        } else {
            estilo.setFont(fuentePrincipal);
        }
        celda.setCellStyle(estilo);
        return celda;
    }

    private XSSFFont buscarFuenteEnWorkBook(final XSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, EstilosConstantes.COLOR_FUENTE_RGB, EstilosConstantes.TAMANIO_FUENTE_12,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteBase(final XSSFCell celda) {
        Font fuenteBase = celda.getSheet().getWorkbook().createFont();
        fuenteBase.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteBase.setFontHeightInPoints((short) 12);
        fuenteBase.setColor(IndexedColors.AUTOMATIC.getIndex());
        celda.getCellStyle().setFont(fuenteBase);
    }

}
