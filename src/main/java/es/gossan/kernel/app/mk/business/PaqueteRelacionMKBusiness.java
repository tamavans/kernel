package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteRelacionMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteRelacionMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteRelacionMKBusiness extends AdapterBasicBusiness<PaqueteRelacionMKDTO, PaqueteRelacionMKMapper>
        implements IPaqueteRelacionMKBusiness {

    private static final long serialVersionUID = -4056055677935728854L;

    @Override
    public void init() {
        // No hacemos nada
    }
}