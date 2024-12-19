package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IRetryCreateLineAteneaBusiness extends Serializable {

    String send(Long codCliente, Long codAbonado) throws RuleException, BusinessException, ApiException;
}
