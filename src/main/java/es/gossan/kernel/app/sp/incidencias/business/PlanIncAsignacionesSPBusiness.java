package es.gossan.kernel.app.sp.incidencias.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.PlanIncAsignacionesSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.PlanIncAsignacionesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlanIncAsignacionesSPBusiness extends AdapterBasicBusiness<PlanIncAsignacionesSPDTO, PlanIncAsignacionesSPMapper>
        implements IPlanIncAsignacionesSPBusiness {

    private static final long serialVersionUID = 4517158864012229534L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
