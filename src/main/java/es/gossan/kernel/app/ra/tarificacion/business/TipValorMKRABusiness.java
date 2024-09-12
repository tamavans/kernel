package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.TipValorMKRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipValorMKRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipValorMKRABusiness extends AdapterBasicBusiness<TipValorMKRADTO, TipValorMKRAMapper> implements ITipValorMKRABusiness {

    private static final long serialVersionUID = -1019968009199045885L;

    @Override
    public void init() {
        // No hacemos nada
    }
}