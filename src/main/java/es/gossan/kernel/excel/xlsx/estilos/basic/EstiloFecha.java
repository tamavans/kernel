package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.common.utils.Constantes;
import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloFecha extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(Constantes.DateFormat.EU_DATE));
        celda.setCellStyle(estilo);
        return celda;
    }

}
