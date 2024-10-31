package es.gossan.kernel.excel.xlsx.estilos;

import org.apache.poi.xssf.usermodel.XSSFCell;

public abstract class EstiloCeldaDecorador implements IEstilo {

    private IEstilo component;

    public XSSFCell aplicarEstilos(XSSFCell celda) {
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
