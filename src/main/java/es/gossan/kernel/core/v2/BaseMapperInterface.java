package es.gossan.kernel.core.v2;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * Interfaz base para los mapeadores de entidades, proporcionando operaciones CRUD y de consulta sobre objetos de transferencia de datos (DTO).
 *
 * @param <E>
 *            Tipo del DTO principal gestionado por el mapeador.
 * @param <F>
 *            Tipo del DTO utilizado como criterio de búsqueda.
 */
public interface BaseMapperInterface<E extends BasicDTO, F extends BasicDTO> {

    /**
     * Obtiene un objeto por su identificador.
     *
     * @param dto
     *            DTO a obtener, obligatorio informar el id.
     * @return El objeto correspondiente si se encuentra en la base de datos, null en caso contario.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la consulta a la base de datos.
     */
    E getById(E dto) throws GossanMapperException, SQLException;

    /**
     * Guarda un nuevo objeto en la base de datos.
     *
     * @param dto
     *            DTO a guardar.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la operación de inserción.
     */
    void save(E dto) throws GossanMapperException, SQLException;

    /**
     * Actualiza un objeto existente en la base de datos.
     *
     * @param dto
     *            DTO a actualizar con los datos actualizados, obligatorio informar el id.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la operación de actualización.
     */
    void update(E dto) throws GossanMapperException, SQLException;

    /**
     * Elimina un objeto de la base de datos.
     *
     * @param dto
     *            DTO a eliminar, obligatorio informar el id.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la operación de eliminación.
     */
    void delete(E dto) throws GossanMapperException, SQLException;

    /**
     * Obtiene todos los registros de la base de datos.
     *
     * @return Lista de todos los objetos disponibles.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la consulta a la base de datos.
     */
    List<E> getAll() throws GossanMapperException, SQLException;

    /**
     * Busca objetos en la base de datos basándose en los criterios proporcionados.
     *
     * @param criteria
     *            DTO con los criterios de búsqueda.
     * @return Lista de objetos que coinciden con los criterios.
     * @throws GossanMapperException
     *             Si ocurre un error en el mapeo de datos.
     * @throws SQLException
     *             Si ocurre un error en la consulta a la base de datos.
     */
    List<E> find(F criteria) throws GossanMapperException, SQLException;
}
