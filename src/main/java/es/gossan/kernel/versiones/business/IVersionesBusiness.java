package es.gossan.kernel.versiones.business;

import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.versiones.dto.VersionesDTO;
import es.gossan.kernel.versiones.mapper.VersionesMapper;

public interface IVersionesBusiness extends IBasicBusiness<VersionesDTO, VersionesMapper> {

    VersionesDTO getLastVersion() throws BusinessException;

    VersionesDTO getByVersion(VersionesDTO criteria) throws BusinessException;

    VersionesDTO getByFecDesde(VersionesDTO criteria) throws BusinessException;

}
