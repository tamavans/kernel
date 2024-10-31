package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFont;

import es.gossan.kernel.excel.estilos.EstilosConstantes;
import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloCabecera extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());

        XSSFFont fuenteBase = obtenerFuenteCabecera(celda);

        if (fuenteBase == null) {
            crearFuenteCabecera(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        return celda;
    }

    private XSSFFont obtenerFuenteCabecera(XSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, IndexedColors.WHITE.getIndex(), EstilosConstantes.TAMANIO_FUENTE_10,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteCabecera(XSSFCell celda) {

        Font fuenteCabecera = celda.getSheet().getWorkbook().createFont();
        fuenteCabecera.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteCabecera.setFontHeightInPoints((short) 10);
        fuenteCabecera.setColor(IndexedColors.WHITE.getIndex());

        celda.getCellStyle().setFont(fuenteCabecera);
    }
}
