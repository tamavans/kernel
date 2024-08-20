package es.gossan.kernel.app.ge.direccion.mapper;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface DireccionCCMapper extends BaseMapperInterface<DireccionCCDTO> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;

}