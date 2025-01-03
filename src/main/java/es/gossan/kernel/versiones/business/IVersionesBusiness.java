package es.gossan.kernel.versiones.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.versiones.dto.VersionesDTO;

public interface IVersionesBusiness {

    void init();

    VersionesDTO getLastVersion() throws BusinessInternalException;

    VersionesDTO getByVersion(VersionesDTO criteria) throws BusinessInternalException;

    VersionesDTO getByFecDesde(VersionesDTO criteria) throws BusinessInternalException;

    List<VersionesDTO> getAll() throws BusinessInternalException;
}
