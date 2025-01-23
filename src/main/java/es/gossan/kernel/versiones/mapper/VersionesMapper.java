package es.gossan.kernel.versiones.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.versiones.dto.VersionesDTO;

public interface VersionesMapper extends BaseMapperInterface<VersionesDTO> {

    VersionesDTO getLastVersion() throws GossanMapperException, SQLException;

    VersionesDTO getByVersion(VersionesDTO criteria) throws GossanMapperException, SQLException;

    VersionesDTO getByFecDesde(VersionesDTO criteria) throws GossanMapperException, SQLException;

}