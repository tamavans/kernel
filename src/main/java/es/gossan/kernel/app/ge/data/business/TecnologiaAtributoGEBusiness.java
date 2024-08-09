package es.gossan.kernel.app.ge.data.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.TecnologiaAtributoGEDTO;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaAtributoGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TecnologiaAtributoGEBusiness extends AdapterBasicBusiness<TecnologiaAtributoGEDTO, TecnologiaAtributoGEMapper>
        implements ITecnologiaAtributoGEBusiness {

    private static final long serialVersionUID = -1093930003196119517L;

    @Override
    public void init() {
        // No hacemos hada
    }
}