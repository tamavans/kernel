package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.MikrokitConnPRDTO;
import es.gossan.kernel.app.pr.mapper.MikrokitConnPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MikrokitConnPRBusiness extends AdapterBasicBusiness<MikrokitConnPRDTO, MikrokitConnPRMapper> implements IMikrokitConnPRBusiness {

    private static final long serialVersionUID = 653910178420418681L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
