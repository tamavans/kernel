package es.gossan.kernel.system.communication.sms.business;

import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISMSFacade {

    void enviarSMS(SMSDTO smsdto) throws BusinessException, RuleException;

    SMSDTO consultaCreditos() throws BusinessException, RuleException;
}
