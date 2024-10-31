package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFFont;

import es.gossan.kernel.excel.estilos.EstilosConstantes;
import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloDato extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        estilo = celda.getCellStyle();
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);

        estilo.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        estilo.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        estilo.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        estilo.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());

        XSSFFont fuenteBase = obtenerFuentes(celda);

        if (fuenteBase == null) {
            crearFuenteDato(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        celda.setCellStyle(estilo);
        return celda;
    }

    private XSSFFont obtenerFuentes(XSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, EstilosConstantes.COLOR_FUENTE_RGB, EstilosConstantes.TAMANIO_FUENTE_10,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    private void crearFuenteDato(XSSFCell celda) {
        Font fuenteDato = celda.getSheet().getWorkbook().createFont();
        fuenteDato.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteDato.setFontHeightInPoints((short) 10);
        fuenteDato.setColor(IndexedColors.AUTOMATIC.getIndex());
        celda.getCellStyle().setFont(fuenteDato);
    }

}
