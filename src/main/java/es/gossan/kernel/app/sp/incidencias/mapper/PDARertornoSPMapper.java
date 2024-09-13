package es.gossan.kernel.app.sp.incidencias.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PDARertornoSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PDARertornoSPMapper extends BaseMapperInterface<PDARertornoSPDTO> {

    List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws SQLException, GossanMapperException;
}