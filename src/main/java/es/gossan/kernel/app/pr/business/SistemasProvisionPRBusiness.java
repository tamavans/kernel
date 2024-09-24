package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;
import es.gossan.kernel.app.pr.mapper.SistemasProvisionPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SistemasProvisionPRBusiness extends AdapterBasicBusiness<SistemasProvisionPRDTO, SistemasProvisionPRMapper>
        implements ISistemasProvisionPRBusiness {

    private static final long serialVersionUID = 1341993098119659569L;

    @Override
    public void init() {
        // No hacemos nada
    }
}