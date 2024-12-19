package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IActionAteneaSubscriberBusiness extends Serializable {

    void cancelNewLine(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void cancelPortability(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void lockNonPayment(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void lockLost(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void unLockStatus(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void cancelMigration(AbonadosCCDTO subscriber) throws RuleException, BusinessException;
}
