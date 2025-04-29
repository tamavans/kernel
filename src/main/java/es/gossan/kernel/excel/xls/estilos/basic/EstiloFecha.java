package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.CellStyle;

import es.gossan.common.utils.Constantes;
import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;

public class EstiloFecha extends EstiloCeldaDecorador {

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(Constantes.DateFormat.EU_DATE));
        celda.setCellStyle(estilo);
        return celda;
    }

}
