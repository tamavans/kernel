package es.gossan.kernel.app.co.cajas.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cajas.ConceptosCajaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosCajaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ConceptosCajaCOMapper extends BaseMapperInterface<ConceptosCajaCODTO> {

    Long conceptoEnUso(ConceptosCajaCODTO dto) throws SQLException, GossanMapperException;
}