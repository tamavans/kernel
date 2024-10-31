package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.CellStyle;

import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;

public class EstiloNumerico extends EstiloCeldaDecorador {

    public static final String FORMATO_ENTERO = "0";

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(FORMATO_ENTERO));
        celda.setCellStyle(estilo);
        return celda;
    }

}
