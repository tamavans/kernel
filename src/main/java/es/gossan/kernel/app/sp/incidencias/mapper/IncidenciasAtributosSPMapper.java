package es.gossan.kernel.app.sp.incidencias.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasAtributosSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasAtributosSPMapper extends BaseMapperInterface<IncidenciasAtributosSPDTO> {

    List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws SQLException, GossanMapperException;
}