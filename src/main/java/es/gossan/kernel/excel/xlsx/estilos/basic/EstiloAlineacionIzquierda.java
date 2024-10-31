package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloAlineacionIzquierda extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.LEFT);
        return celda;
    }
}
