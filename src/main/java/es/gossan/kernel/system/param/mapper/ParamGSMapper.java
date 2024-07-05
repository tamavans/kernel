package es.gossan.kernel.system.param.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ParamGS. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ParamGSMapper extends BaseMapperInterface<ParamGSDTO> {

    /**
     * Devuelve el elemento que coincide con la clave
     * 
     * @param criteria
     * @return listado de elementos.
     * @throws GossanMapperException
     */
    ParamGSDTO findByKey(ParamGSDTO criteria) throws GossanMapperException, SQLException;

    int exist(ParamGSDTO criteria) throws GossanMapperException, SQLException;

}