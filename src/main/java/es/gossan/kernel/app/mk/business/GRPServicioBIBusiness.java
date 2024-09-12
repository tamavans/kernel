package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.kernel.app.mk.mapper.GRPServicioBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GRPServicioBIBusiness extends AdapterBasicBusiness<GRPServicioBIDTO, GRPServicioBIMapper> implements IGRPServicioBIBusiness {

    private static final long serialVersionUID = 5709470054822302605L;

    @Override
    public void init() {
        // No hacemos nada
    }
}