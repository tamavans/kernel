package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICreateSubscriberAteneaBusiness extends Serializable {

    void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException, ApiException;

    void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException, ApiException;
}
