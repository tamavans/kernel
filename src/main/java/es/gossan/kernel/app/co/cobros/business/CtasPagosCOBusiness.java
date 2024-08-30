package es.gossan.kernel.app.co.cobros.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.CtasPagosCODTO;
import es.gossan.kernel.app.co.cobros.mapper.CtasPagosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CtasPagosCOBusiness extends AdapterBasicBusiness<CtasPagosCODTO, CtasPagosCOMapper> implements ICtasPagosCOBusiness {

    private static final long serialVersionUID = 6512983150363965172L;

    @Override
    public void init() {
        // No hacemos nada
    }
}