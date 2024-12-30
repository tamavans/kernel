package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;

public interface ILecturaDevolucionesTemplate {

    List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException;
}
