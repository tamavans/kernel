package es.gossan.kernel.versiones.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.versiones.dto.VersionesDTO;

public interface VersionesMapper {

    VersionesDTO getLastVersion() throws GossanMapperException, SQLException;

    VersionesDTO getByVersion(VersionesDTO criteria) throws GossanMapperException, SQLException;

    VersionesDTO getByFecDesde(VersionesDTO criteria) throws GossanMapperException, SQLException;

    List<VersionesDTO> getAll() throws GossanMapperException, SQLException;
}