package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IDeleteAteneaSubscriberBusiness extends Serializable {

    void delete(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;
}
