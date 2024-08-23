package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.TipPlanTarifRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipPlanTarifRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipPlanTarifRABusiness extends AdapterBasicBusiness<TipPlanTarifRADTO, TipPlanTarifRAMapper> implements ITipPlanTarifRABusiness {

    private static final long serialVersionUID = -52958819719335237L;

    @Override
    public void init() {
        // No hacemos nada
    }
}