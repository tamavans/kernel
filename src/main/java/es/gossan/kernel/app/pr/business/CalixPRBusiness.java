package es.gossan.kernel.app.pr.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.CalixPRDTO;
import es.gossan.kernel.app.pr.mapper.CalixPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CalixPRBusiness extends AdapterBasicBusiness<CalixPRDTO, CalixPRMapper> implements ICalixPRBusiness {

    private static final long serialVersionUID = 912915601200224567L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public List<CalixPRDTO> findByLocalidad(final long localidad) throws BusinessException {
        List<CalixPRDTO> list = null;
        try {
            list = getDao().findByLocalidad(new CalixPRDTO() {
                private static final long serialVersionUID = -7087258011651525514L;

                @SuppressWarnings("unused")
                public Long getLocalidad() {
                    return Long.valueOf(localidad);
                }
            });
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return list;
    }
}