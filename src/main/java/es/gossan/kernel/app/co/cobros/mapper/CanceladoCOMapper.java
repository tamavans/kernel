package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CanceladoCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CanceladoCOMapper extends BaseMapperInterface<CanceladoCODTO> {

    Double totalDeudaCancelada(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    void updateCambioFactura(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    Long obtenerNumEjecucion() throws SQLException, GossanMapperException;
}