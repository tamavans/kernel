package es.gossan.kernel.app.cc.abonados.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoObsCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoObsCCBusiness extends AdapterBasicBusiness<AbonadoObsCCDTO, AbonadoObsCCMapper> implements IAbonadoObsCCBusiness {

    private static final long serialVersionUID = 1396008535748717479L;

    @Override
    public void init() {
        // No hacemos nada
    }
}