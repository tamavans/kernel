package es.gossan.kernel.app.co.cobros.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CobroCODTO;

public interface ICobrosCOBusiness {
    void chargesCreditCard(CobroCODTO cobro) throws BusinessException, RuleException, ApiException;
}
