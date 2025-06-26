package es.gossan.kernel.app.cc.clientes;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IClienteCCDTOConverter {

    ClientesBIDTO toBIDTO(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;
}
