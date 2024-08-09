package es.gossan.kernel.app.cc.atributos.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AtributosMapper extends BaseMapperInterface<AtributosDTO> {

    /**
     * Busca si existe el atributo en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     */
    Integer exists(AtributosDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Valida si se puede borrar el registro, 0 no hay referencias 1 si hay referencias.
     * 
     * @param critera
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer validarBorrar(AtributosDTO critera) throws GossanMapperException, SQLException;

}
