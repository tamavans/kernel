package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.FranConsumoRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.FranConsumoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FranConsumoRABusiness extends AdapterBasicBusiness<FranConsumoRADTO, FranConsumoRAMapper> implements IFranConsumoRABusiness {

    private static final long serialVersionUID = -961684590500837363L;

    @Override
    public void init() {
        // No hacemos nada
    }
}