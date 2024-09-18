package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.EjecucionesPRDTO;
import es.gossan.kernel.app.pr.mapper.EjecucionesPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EjecucionesPRBusiness extends AdapterBasicBusiness<EjecucionesPRDTO, EjecucionesPRMapper> implements IEjecucionesPRBusiness {

    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
