package es.gossan.kernel.app.sp.incidencias.business;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IIncidenciasAsignacionesSPBusiness extends IBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException;

    void deleteIncidencia(long id) throws BusinessException;
}