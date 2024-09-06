package es.gossan.kernel.app.ra.llamadas.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.LlamadaCableMovilRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaCableMovilRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LlamadaCableMovilRABusiness extends AdapterBasicBusiness<LlamadaCableMovilRADTO, LlamadaCableMovilRAMapper>
        implements ILlamadaCableMovilRABusiness {

    private static final long serialVersionUID = -3661387950665208315L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public Date findIniLlamada(LlamadaCableMovilRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumLlamante())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

}