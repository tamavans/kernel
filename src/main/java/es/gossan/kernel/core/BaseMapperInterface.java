package es.gossan.kernel.core;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface BaseMapperInterface<E extends BasicDTO> {

    /**
     * Obtiene el objeto de dominio con id indicado.
     * 
     * @param dto
     *            será oblitorio que informe el campo cod.
     * @return devuelve la entidad si existe, en otro caso null.
     */
    E getById(E dto) throws GossanMapperException, SQLException;

    /**
     * persiste un objeto de dominio.
     * 
     * @param dto
     *            objeto a persistir
     */
    void save(E dto) throws GossanMapperException, SQLException;

    /**
     * Actualiza un objeto de dominio.
     * 
     * @param dto
     * @return devuelve el objeto actualizado.
     * @throws GossanMapperException
     */
    void update(E dto) throws GossanMapperException, SQLException;

    /**
     * elimina el objeto de dominio por id.
     * 
     * @param dto
     *            obligatorio informar el id.
     * @return entidad.
     */
    void delete(E dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve todos los elementos de domino.
     * 
     * @return listado de elementos.
     * @throws GossanMapperException
     */
    List<E> getAll() throws GossanMapperException, SQLException;

    /**
     * Devuelve todos los elementos de domino que cumplen con las condiciones del objeto criteria.
     * 
     * @param criteria
     * @return listado de elementos.
     * @throws GossanMapperException
     */
    List<E> find(E criteria) throws GossanMapperException, SQLException;

}
