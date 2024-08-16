package es.gossan.kernel.app.re.informes.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.re.informes.BKInformesREDTO;
import es.gossan.kernel.app.re.informes.mapper.BKInformesREMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BKInformesREBusiness extends AdapterBasicBusiness<BKInformesREDTO, BKInformesREMapper> implements IBKInformesREBusiness {

    private static final long serialVersionUID = 7644467019367713436L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
