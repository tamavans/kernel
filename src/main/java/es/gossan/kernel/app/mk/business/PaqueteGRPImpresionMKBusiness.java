package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteGRPImpresionMKBusiness extends AdapterBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper>
        implements IPaqueteGRPImpresionMKBusiness {

    private static final long serialVersionUID = -797728797425852498L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException {
        try {
            getDao().deleteByPackage(p);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}