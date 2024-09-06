package es.gossan.kernel.app.ra.llamadas.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio LlamadaRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface LlamadaRAMapper extends BaseMapperInterface<LlamadaRADTO> {

    int cambiarAbonadoCliente(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> numLlamadasPorCarrierMesCurso(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> minNumLlamadasPorCarrier(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> findOMV(LlamadaRADTO dto) throws SQLException, GossanMapperException;
}