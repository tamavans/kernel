package es.gossan.kernel.app.cc.clientes.business;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IConfigureClienteCCBusiness {

    void setUpForNew(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;

    void setUpForUpdate(ClienteCCDTO dto, ClienteCCDTO original) throws BusinessException, RuleException, ApiException;
}
