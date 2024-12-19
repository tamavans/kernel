package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.update.UpdateLine;

public interface IUpdateSubscriberAteneaBusiness extends Serializable {

    void update(AbonadosCCDTO subscriber, UpdateLine updatePackageAtenea) throws RuleException, BusinessException, ApiException;
}
