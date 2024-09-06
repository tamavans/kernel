package es.gossan.kernel.app.ra.llamadas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.CarrierRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.CarrierRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CarrierRABusiness extends AdapterBasicBusiness<CarrierRADTO, CarrierRAMapper> implements ICarrierRABusiness {

    private static final long serialVersionUID = 1468654815227656612L;

    @Override
    public void init() {
        // No hacemos nada
    }
}