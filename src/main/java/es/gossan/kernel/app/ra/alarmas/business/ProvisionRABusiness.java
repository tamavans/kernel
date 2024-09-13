package es.gossan.kernel.app.ra.alarmas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.alarmas.ProvisionRADTO;
import es.gossan.kernel.app.ra.alarmas.mapper.ProvisionRAMapper;
import es.gossan.kernel.app.ra.llamadas.business.IProvisionRABusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProvisionRABusiness extends AdapterBasicBusiness<ProvisionRADTO, ProvisionRAMapper> implements IProvisionRABusiness {

    private static final long serialVersionUID = 8421700637227845086L;

    @Override
    public void init() {
        // No hacemos nada
    }

}