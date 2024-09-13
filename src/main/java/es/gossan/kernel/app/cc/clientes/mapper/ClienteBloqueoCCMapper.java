package es.gossan.kernel.app.cc.clientes.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ClienteBloqueoCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ClienteBloqueoCCMapper extends BaseMapperInterface<ClienteBloqueoCCDTO> {

    long bloqueado(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;

    long bloqueoPorFallecimiento(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;

    void guardarBloqueo(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;
}