package es.gossan.kernel.app.ra.llamadas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.DesFranHorAsocRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DesFranHorAsocRABusiness extends AdapterBasicBusiness<DesFranHorAsocRADTO, DesFranHorAsocRAMapper> implements IDesFranHorAsocRABusiness {

    private static final long serialVersionUID = 2049608244346413717L;

    @Override
    public void init() {
        // No hacemos nada
    }
}