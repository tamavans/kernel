package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IChangeSimAteneaBusiness extends Serializable {

    void changeSIM(Long codAbonado, String newIccid, boolean charge) throws RuleException, BusinessException, ApiException;
}
