package es.gossan.kernel.app.sp.incidencias.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAsignacionesSPBusiness extends AdapterBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper>
        implements IIncidenciasAsignacionesSPBusiness {

    private static final long serialVersionUID = -712847755936701496L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidenciaPaso() == null || dto.getIncidenciaPaso().getIncidencia() == null
                || dto.getIncidenciaPaso().getIncidencia().getId() == null || dto.getIncidenciaPaso().getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().actualizarIncidenciasAsignaciones(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteIncidencia(long id) throws BusinessException {
        try {
            getDao().deleteIncidencia(id);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}