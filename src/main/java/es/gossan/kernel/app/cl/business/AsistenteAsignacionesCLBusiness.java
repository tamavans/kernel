package es.gossan.kernel.app.cl.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;
import es.gossan.kernel.app.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsistenteAsignacionesCLBusiness extends AdapterBasicBusiness<AsistenteAsignacionesCLDTO, AsistenteAsignacionesCLMapper>
        implements IAsistenteAsignacionesCLBusiness {

    private static final long serialVersionUID = -6123186776731532515L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
