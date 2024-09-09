package es.gossan.kernel.app.co.cajas.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CabecerasCajaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CabecerasCajaCOMapper extends BaseMapperInterface<CabecerasCajaCODTO> {

    /**
     * obtiene las cabeceras asociadas a la caja indicada que esten vacias, si ya existe una cabecera cerrada para la caja indicada no devuelve nada.
     * 
     * @param dto
     *            contiene el filtro con el codigo de la caja, este valor será obligatorio.
     * @return listado de cabeceras asociadas con la caja.
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<CabecerasCajaCODTO> obtenerCabecerasVacias(CabecerasCajaCODTO dto) throws SQLException, GossanMapperException;

    Long estaCabCajaCerrada(CabecerasCajaCODTO dto) throws SQLException, GossanMapperException;
}