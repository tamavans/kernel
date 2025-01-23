package es.gossan.kernel.versiones.business;

import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.versiones.dto.VersionesDTO;
import es.gossan.kernel.versiones.mapper.VersionesMapper;

public class VersionesBusiness extends AdapterBasicBusiness<VersionesDTO, VersionesMapper> implements IVersionesBusiness {

    private static final long serialVersionUID = -2784280629212981825L;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    @Override
    public VersionesDTO getLastVersion() throws BusinessException {
        try {
            return getDao().getLastVersion();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public VersionesDTO getByVersion(VersionesDTO criteria) throws BusinessException {
        try {
            return getDao().getByVersion(criteria);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public VersionesDTO getByFecDesde(VersionesDTO criteria) throws BusinessException {
        try {
            return getDao().getByFecDesde(criteria);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

}
