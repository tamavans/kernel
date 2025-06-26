package es.gossan.kernel.app.cc.clientes.business;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IPersonalizeClienteCCBusiness {

    void personalizeForNew(ClienteCCDTO dto, ClienteCCDTO created) throws BusinessException, RuleException, ApiException;
}
