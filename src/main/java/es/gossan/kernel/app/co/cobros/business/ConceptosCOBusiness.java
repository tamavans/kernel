package es.gossan.kernel.app.co.cobros.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.kernel.app.co.cobros.mapper.ConceptosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConceptosCOBusiness extends AdapterBasicBusiness<ConceptosCODTO, ConceptosCOMapper> implements IConceptosCOBusiness {

    private static final long serialVersionUID = -1200498578150095412L;

    @Override
    public void init() {
        // No hacemos nada
    }

}