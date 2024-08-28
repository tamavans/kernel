package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteIncidenciaMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteIncidenciaMKBusiness extends AdapterBasicBusiness<PaqueteIncidenciaMKDTO, PaqueteIncidenciaMKMapper>
        implements IPaqueteIncidenciaMKBusiness {

    private static final long serialVersionUID = -5765916701715173306L;

    @Override
    public void init() {
        // No hacemos nada
    }
}