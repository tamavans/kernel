package es.gossan.kernel.excel.xlsx.estilos;

import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.kernel.excel.estilos.TipoEstilo;
import es.gossan.kernel.excel.exception.EstiloException;

public interface IEstilosFacade {

    void aplicarEstilos(TipoEstilo tipo, XSSFCell celda) throws EstiloException;
}
