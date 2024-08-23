package es.gossan.kernel.app.cc.clientes.business;

import java.util.List;

import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteAtributoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IClienteAtributoCCBusiness extends IBasicBusiness<ClienteAtributoCCDTO, ClienteAtributoCCMapper> {

    ClienteAtributoCCDTO persistir(ClienteAtributoCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException, RuleException;

    List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException;

    String findMaxValue(ClienteAtributoCCDTO dto) throws BusinessException;

    String obtenerIdiomaCliente(ClienteCCDTO cliente) throws BusinessException;
}