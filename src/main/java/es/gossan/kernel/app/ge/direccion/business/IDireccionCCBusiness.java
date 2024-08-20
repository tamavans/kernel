package es.gossan.kernel.app.ge.direccion.business;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.kernel.app.ge.direccion.mapper.DireccionCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IDireccionCCBusiness extends IBasicBusiness<DireccionCCDTO, DireccionCCMapper> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;
}