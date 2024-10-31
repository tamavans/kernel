package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;
import es.gossan.kernel.excel.estilos.EstilosConstantes;

public class EstiloCabecera extends EstiloCeldaDecorador {

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        celda.getSheet().getWorkbook().getCustomPalette().setColorAtIndex(HSSFColor.HSSFColorPredefined.CORAL.getIndex(), (byte) 128, (byte) 128,
                (byte) 128);
        estilo.setFillForegroundColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());

        HSSFFont fuenteBase = obtenerFuenteCabecera(celda);

        if (fuenteBase == null) {
            crearFuenteCabecera(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        return celda;
    }

    private HSSFFont obtenerFuenteCabecera(HSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, IndexedColors.WHITE.getIndex(), EstilosConstantes.TAMANIO_FUENTE_10,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteCabecera(HSSFCell celda) {

        Font fuenteCabecera = celda.getSheet().getWorkbook().createFont();
        fuenteCabecera.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteCabecera.setFontHeightInPoints((short) 10);
        fuenteCabecera.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());

        celda.getCellStyle().setFont(fuenteCabecera);
    }
}
