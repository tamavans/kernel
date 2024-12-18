package es.gossan.kernel.core.mail.business.personalize;

import java.util.List;
import java.util.Map;

import es.gossan.common.dto.mail.InLineDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IPersonalizeFacturaMailBusiness {

    public void updateParamsTemplate(Map<String, String> paramsTemplate) throws BusinessException, RuleException, ApiException;

    public void updateInLine(List<InLineDTO> listInLine) throws BusinessException, RuleException, ApiException;
}
