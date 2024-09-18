package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.IPTVPRDTO;
import es.gossan.kernel.app.pr.mapper.IPTVPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IPTVPRBusiness extends AdapterBasicBusiness<IPTVPRDTO, IPTVPRMapper> implements IIPTVPRBusiness {

    private static final long serialVersionUID = 8735552759978770657L;

    @Override
    public void init() {
        // No hacemos nada
    }
}