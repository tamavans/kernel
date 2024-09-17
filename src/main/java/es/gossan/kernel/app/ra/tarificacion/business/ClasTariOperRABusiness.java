package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.ClasTariOperRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.ClasTariOperRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClasTariOperRABusiness extends AdapterBasicBusiness<ClasTariOperRADTO, ClasTariOperRAMapper> implements IClasTariOperRABusiness {

    private static final long serialVersionUID = 3037594204621289825L;

    @Override
    public void init() {
        // No hacemos nada
    }
}