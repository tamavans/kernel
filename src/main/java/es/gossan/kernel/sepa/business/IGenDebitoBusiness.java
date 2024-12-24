package es.gossan.kernel.sepa.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;

public interface IGenDebitoBusiness {

    void doRemesa(GenDebitoDTO dto) throws BusinessException, RuleException;
}
