package es.gossan.kernel.app.co.cobros.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.MotivosDevCODTO;
import es.gossan.kernel.app.co.cobros.mapper.MotivosDevCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MotivosDevCOBusiness extends AdapterBasicBusiness<MotivosDevCODTO, MotivosDevCOMapper> implements IMotivosDevCOBusiness {

    private static final long serialVersionUID = 8566339619377577573L;

    @Override
    public void init() {
        // No hacemos nada
    }

}