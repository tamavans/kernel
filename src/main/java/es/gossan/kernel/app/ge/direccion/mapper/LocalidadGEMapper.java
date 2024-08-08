package es.gossan.kernel.app.ge.direccion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface LocalidadGEMapper extends BaseMapperInterface<LocalidadGEDTO> {

    List<LocalidadGEDTO> exists(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    Integer existsPostalCode(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;

    void deleteCodigoPostal(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;

    /**
     * Comprueba que no existen dependencias para mantener la integridad referencial al realizar el borrado.
     * 
     * @param dto
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;
}
