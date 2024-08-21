package es.gossan.kernel.app.ge.direccion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.kernel.app.ge.direccion.mapper.TipoDireccionCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoDireccionCCBusiness extends AdapterBasicBusiness<TipoDireccionCCDTO, TipoDireccionCCMapper> implements ITipoDireccionCCBusiness {

    private static final long serialVersionUID = -270512408162009728L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
