package es.gossan.kernel.app.cc.clientes.business;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IValidarClienteCCBusiness {

    void checkForNew(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException;

    void checkForUpdate(ClienteCCDTO dto, ClienteCCDTO original) throws RuleException, BusinessException, ApiException;
}
