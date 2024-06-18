package es.gossan.kernel.app.ge.direccion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio TipoCalleCC.
 * 
 * @author jmsanchezmartagon
 **/
public interface TipoCalleCCMapper extends BaseMapperInterface<TipoCalleCCDTO> {
    Long exists(TipoCalleCCDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(TipoCalleCCDTO dto) throws GossanMapperException, SQLException;
}