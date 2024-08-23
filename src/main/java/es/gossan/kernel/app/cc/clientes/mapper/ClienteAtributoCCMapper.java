package es.gossan.kernel.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ClienteAtributoCCMapper extends BaseMapperInterface<ClienteAtributoCCDTO> {

    List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;

    List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;

    String findMaxValue(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;
}