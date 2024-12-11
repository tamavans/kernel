package es.gossan.kernel.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ClienteFacturasCCMapper extends BaseMapperInterface<ClienteFacturasCCDTO> {

    List<String> validarDelete(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCoRefRemesa(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCliente(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;
}
