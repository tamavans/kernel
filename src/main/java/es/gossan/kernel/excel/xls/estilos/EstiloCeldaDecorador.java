package es.gossan.kernel.excel.xls.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

public abstract class EstiloCeldaDecorador implements IEstilo {

    private IEstilo component;

    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        return celda;
    }

    public IEstilo getComponent() {
        return component;
    }

    public void setComponent(IEstilo component) {
        this.component = component;
    }

}
