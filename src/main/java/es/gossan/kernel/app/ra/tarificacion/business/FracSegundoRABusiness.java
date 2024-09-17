package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.FracSegundoRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.FracSegundoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FracSegundoRABusiness extends AdapterBasicBusiness<FracSegundoRADTO, FracSegundoRAMapper> implements IFracSegundoRABusiness {

    private static final long serialVersionUID = 1873159578160595478L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
