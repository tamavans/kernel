package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ClientesBIMapper extends BaseMapperInterface<ClientesBIDTO> {

    void actualizarPeriodoANoFacturado(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void updateDir(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    Long contarPeriodosNofacturados(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void duplicarCliente(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    List<ClientesBIDTO> findBasic(ClientesBIDTO dto) throws SQLException, GossanMapperException;

}