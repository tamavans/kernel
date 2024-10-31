package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloNumericoDecimal extends EstiloCeldaDecorador {

    public static final String FORMATO_DECIMAL = "#0.0#";

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(FORMATO_DECIMAL));
        celda.setCellStyle(estilo);
        return celda;
    }

}
