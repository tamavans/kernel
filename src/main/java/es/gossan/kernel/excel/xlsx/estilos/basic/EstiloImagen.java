package es.gossan.kernel.excel.xlsx.estilos.basic;

import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.kernel.excel.xlsx.estilos.EstiloCeldaDecorador;

public class EstiloImagen extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        return celda;
    }

}
