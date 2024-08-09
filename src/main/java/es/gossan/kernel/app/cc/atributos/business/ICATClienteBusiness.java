package es.gossan.kernel.app.cc.atributos.business;

import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.kernel.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ICATClienteBusiness extends IBasicBusiness<CATClienteDTO, CATClienteMapper> {

    CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException;

    CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException;
}
