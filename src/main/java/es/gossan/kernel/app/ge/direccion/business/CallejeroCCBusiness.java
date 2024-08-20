package es.gossan.kernel.app.ge.direccion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.CallejeroCCDTO;
import es.gossan.kernel.app.ge.direccion.mapper.CallejeroCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CallejeroCCBusiness extends AdapterBasicBusiness<CallejeroCCDTO, CallejeroCCMapper> implements ICallejeroCCBusiness {

    private static final long serialVersionUID = 4780102564618677866L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodCallejero())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        // No hacemos nada
    }
}