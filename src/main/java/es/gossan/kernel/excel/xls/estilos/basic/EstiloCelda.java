package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import es.gossan.kernel.excel.estilos.EstilosConstantes;
import es.gossan.kernel.excel.xls.estilos.IEstilo;

public class EstiloCelda implements IEstilo {

    public HSSFCell aplicarEstilos(HSSFCell celda) {
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        HSSFFont fuentePrincipal = buscarFuenteEnWorkBook(celda);

        if (fuentePrincipal == null) {
            crearFuenteBase(celda);
        } else {
            estilo.setFont(fuentePrincipal);
        }
        celda.setCellStyle(estilo);
        return celda;
    }

    private HSSFFont buscarFuenteEnWorkBook(final HSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, EstilosConstantes.COLOR_FUENTE_RGB, EstilosConstantes.TAMANIO_FUENTE_12,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteBase(final HSSFCell celda) {
        Font fuenteBase = celda.getSheet().getWorkbook().createFont();
        fuenteBase.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteBase.setFontHeightInPoints((short) 12);
        HSSFPalette palette = celda.getSheet().getWorkbook().getCustomPalette();
        // replacing the standard color with freebsd.org red
        palette.setColorAtIndex(HSSFColor.HSSFColorPredefined.LEMON_CHIFFON.getIndex(), EstilosConstantes.COLOR_FUENTE_COMP_ROJO_RBG,
                EstilosConstantes.COLOR_FUENTE_COMP_VERDE_RGB, EstilosConstantes.COLOR_FUENTE_COMP_AZUL_RGB);
        fuenteBase.setColor(HSSFColor.HSSFColorPredefined.LEMON_CHIFFON.getIndex());
        celda.getCellStyle().setFont(fuenteBase);
    }
}
