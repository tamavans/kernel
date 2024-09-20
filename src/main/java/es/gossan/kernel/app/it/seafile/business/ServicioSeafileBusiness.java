package es.gossan.kernel.app.it.seafile.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.seafile.ServicioSeafileDTO;
import es.gossan.kernel.app.it.seafile.mapper.ServicioSeafileMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioSeafileBusiness extends AdapterBasicBusiness<ServicioSeafileDTO, ServicioSeafileMapper> implements IServicioSeafileBusiness {

    private static final long serialVersionUID = -5094176203779377985L;

    @Override
    public void init() {
        // No hacemos nada
    }
}