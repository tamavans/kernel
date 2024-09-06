package es.gossan.kernel.app.ra.llamadas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.TipLlamadaRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipLlamadaRABusiness extends AdapterBasicBusiness<TipLlamadaRADTO, TipLlamadaRAMapper> implements ITipLlamadaRABusiness {

    private static final long serialVersionUID = -4356402171650719289L;

    @Override
    public void init() {
        // No hacemos nada
    }
}