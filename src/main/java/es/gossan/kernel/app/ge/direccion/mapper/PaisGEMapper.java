package es.gossan.kernel.app.ge.direccion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaisGEMapper extends BaseMapperInterface<PaisGEDTO> {

    List<PaisGEDTO> exists(PaisGEDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integridad 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(PaisGEDTO criteria) throws GossanMapperException, SQLException;

    List<PaisGEDTO> obtenerPaisDefault() throws GossanMapperException, SQLException;
}
