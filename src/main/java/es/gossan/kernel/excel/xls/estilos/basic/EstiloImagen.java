package es.gossan.kernel.excel.xls.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;

import es.gossan.kernel.excel.xls.estilos.EstiloCeldaDecorador;

public class EstiloImagen extends EstiloCeldaDecorador {

    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        return celda;
    }

}
