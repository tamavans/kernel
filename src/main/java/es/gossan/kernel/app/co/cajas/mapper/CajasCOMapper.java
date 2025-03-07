package es.gossan.kernel.app.co.cajas.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CajasCOMapper extends BaseMapperInterface<CajasCODTO> {

    /**
     * Devuelve el numero de operaciones en curso que tiene abierta una caja.
     * 
     * @param dto
     *            Filtro que contiene el codigo de la caja, sera un valor obligatorio
     * @return Numero de operaciones en curso que tiene abierta una caja.
     */
    Long operacionesEnCurso(CajasCODTO dto) throws SQLException, GossanMapperException;

    Long existsName(CajasCODTO dto) throws SQLException, GossanMapperException;

}