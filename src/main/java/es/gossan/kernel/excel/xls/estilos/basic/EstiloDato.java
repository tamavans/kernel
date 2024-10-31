package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;
import es.gossan.kernel.excel.estilos.EstilosConstantes;

public class EstiloDato extends EstiloCeldaDecorador {

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        estilo = celda.getCellStyle();
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);

        estilo.setBottomBorderColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());
        estilo.setLeftBorderColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());
        estilo.setRightBorderColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());
        estilo.setTopBorderColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());

        HSSFFont fuenteBase = obtenerFuentes(celda);

        if (fuenteBase == null) {
            crearFuenteDato(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        celda.setCellStyle(estilo);
        return celda;
    }

    private HSSFFont obtenerFuentes(HSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, EstilosConstantes.COLOR_FUENTE_RGB, EstilosConstantes.TAMANIO_FUENTE_10,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteDato(HSSFCell celda) {
        Font fuenteDato = celda.getSheet().getWorkbook().createFont();
        fuenteDato.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteDato.setFontHeightInPoints((short) 10);
        fuenteDato.setColor(HSSFColor.HSSFColorPredefined.LEMON_CHIFFON.getIndex());
        celda.getCellStyle().setFont(fuenteDato);
    }

}
