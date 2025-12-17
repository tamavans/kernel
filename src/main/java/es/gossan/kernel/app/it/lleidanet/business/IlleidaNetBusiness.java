package es.gossan.kernel.app.it.lleidanet.business;

import java.util.List;

import es.gossan.common.dto.core.StreamDTO;
import es.gossan.it.lleidanet.model.ConfigDTO;
import es.gossan.it.lleidanet.model.NotificationDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IlleidaNetBusiness {

    List<ConfigDTO> getConfigList() throws BusinessException;

    void notification(NotificationDTO dto) throws BusinessException, RuleException, ApiException;

    void sign(Integer configId, StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException, ApiException;

    boolean isActive();

}
