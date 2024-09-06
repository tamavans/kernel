package es.gossan.kernel.app.ra.llamadas.mapper;

import java.sql.SQLException;
import java.util.Date;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaCableMovilRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio LlamadaCableMovilRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface LlamadaCableMovilRAMapper extends BaseMapperInterface<LlamadaCableMovilRADTO> {

    Date findIniLlamada(LlamadaCableMovilRADTO dto) throws SQLException, GossanMapperException;
}