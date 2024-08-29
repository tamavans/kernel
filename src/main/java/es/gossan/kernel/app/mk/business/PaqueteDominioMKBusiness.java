package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteDominioMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteDominioMKBusiness extends AdapterBasicBusiness<PaqueteDominioMKDTO, PaqueteDominioMKMapper> implements IPaqueteDominioMKBusiness {

    private static final long serialVersionUID = -789706639373916600L;

    @Override
    public void init() {
        // No hacemos nada
    }
}