package es.gossan.kernel.app.ge.data.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.kernel.app.ge.data.mapper.TipoImpresionGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoImpresionGEBusiness extends AdapterBasicBusiness<TipoImpresionGEDTO, TipoImpresionGEMapper> implements ITipoImpresionGEBusiness {

    private static final long serialVersionUID = -7919005218290240915L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
