package es.gossan.kernel.app.co.cajas.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CajasCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CajasCOMapper extends BaseMapperInterface<CajasCODTO> {

    /**
     * Devuelve el numero de operaciones en curso que tiene abierta una caja.
     * 
     * @param dto
     *            filtro que contiene el codigo de la caja, sera un valor obligatorio
     * @return devuelve el numero de operaciones.
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long operacionesEnCurso(CajasCODTO dto) throws SQLException, GossanMapperException;
}