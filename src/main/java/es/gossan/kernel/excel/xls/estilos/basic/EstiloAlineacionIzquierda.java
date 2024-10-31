package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;

public class EstiloAlineacionIzquierda extends EstiloCeldaDecorador {

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.LEFT);
        return celda;
    }
}
