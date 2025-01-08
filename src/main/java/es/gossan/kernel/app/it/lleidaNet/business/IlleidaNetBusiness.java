package es.gossan.kernel.app.it.lleidaNet.business;

import java.util.List;

import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IlleidaNetBusiness {

    List<ConfigDTO> getConfigList() throws BusinessException;

    void notification(NotificationDTO dto) throws BusinessException, RuleException, ApiException;

    void sign(Integer configId, StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException, ApiException;

}
