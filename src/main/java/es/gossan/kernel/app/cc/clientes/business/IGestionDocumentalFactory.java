package es.gossan.kernel.app.cc.clientes.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IGestionDocumentalFactory {

    IGestionDocumentalStrategy getStrategy() throws RuleException, BusinessException, ApiException;

    IGestionDocumentalStrategy getStrategy(String strategy) throws RuleException, BusinessException, ApiException;
}
