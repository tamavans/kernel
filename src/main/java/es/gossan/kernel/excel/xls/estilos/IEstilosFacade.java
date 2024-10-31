package es.gossan.kernel.excel.xls.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

import es.gossan.kernel.excel.estilos.TipoEstilo;
import es.gossan.kernel.excel.exception.EstiloException;

public interface IEstilosFacade {

    void aplicarEstilos(TipoEstilo tipo, HSSFCell celda) throws EstiloException;
}
