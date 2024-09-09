package es.gossan.kernel.app.co.cajas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cajas.MonedasCODTO;
import es.gossan.kernel.app.co.cajas.mapper.MonedasCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MonedasCOBusiness extends AdapterBasicBusiness<MonedasCODTO, MonedasCOMapper> implements IMonedasCOBusiness {

    private static final long serialVersionUID = -5954584268103219875L;

    @Override
    public void init() {
        // No hacemos nada
    }
}