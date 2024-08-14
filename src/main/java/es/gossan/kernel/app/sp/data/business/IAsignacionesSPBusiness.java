package es.gossan.kernel.app.sp.data.business;

import java.util.List;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAsignacionesSPBusiness extends IBasicBusiness<AsignacionesSPDTO, AsignacionesSPMapper> {

    List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws RuleException, BusinessException;

    List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws BusinessException, ApiException;
}
