package es.gossan.kernel.app.co.cobros.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IProcessDevolucionesBancariasBusiness {

    List<DevolucionDTO> leerDevoucionesDesdeArchivo(GenCSBSEPADTO dto) throws RuleException, BusinessException, ApiException;

    ErroresRecepcionCSBDTO procesarDevolucion(DevolucionDTO devolucion) throws RuleException, BusinessException, ApiException;

    List<ErroresRecepcionCSBDTO> validarDevoluciones(List<DevolucionDTO> devoluciones, GenCSBSEPADTO dto) throws BusinessException, RuleException;
}
