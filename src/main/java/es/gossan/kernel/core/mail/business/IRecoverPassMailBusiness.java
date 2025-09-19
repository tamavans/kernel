package es.gossan.kernel.core.mail.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IRecoverPassMailBusiness {

    void sendMail(long codCliente) throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException;

}