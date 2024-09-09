package es.gossan.kernel.app.co.cajas.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ArqueosCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ArqueosCOMapper extends BaseMapperInterface<ArqueosCODTO> {

    List<ArqueosCODTO> obtenerMonedasArqueo() throws SQLException, GossanMapperException;
}