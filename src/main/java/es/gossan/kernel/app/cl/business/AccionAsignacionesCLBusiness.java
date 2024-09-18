package es.gossan.kernel.app.cl.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.AccionAsignacionesCLDTO;
import es.gossan.kernel.app.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionAsignacionesCLBusiness extends AdapterBasicBusiness<AccionAsignacionesCLDTO, AccionAsignacionesCLMapper>
        implements IAccionAsignacionesCLBusiness {

    private static final long serialVersionUID = -7240931832498877079L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
