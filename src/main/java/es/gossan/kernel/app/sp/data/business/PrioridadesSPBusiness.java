package es.gossan.kernel.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.kernel.app.sp.data.mapper.PrioridadesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PrioridadesSPBusiness extends AdapterBasicBusiness<PrioridadesSPDTO, PrioridadesSPMapper> implements IPrioridadesSPBusiness {

    private static final long serialVersionUID = 8303634954889048722L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PrioridadesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validatePrioridadesSP(dto);
    }

    @Override
    protected void beforeModify(PrioridadesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validatePrioridadesSP(dto);
    }

    private void validatePrioridadesSP(PrioridadesSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_PRIORIDADES_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_PRIORIDADES_VAL_DEF));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(PrioridadesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PRIORIDADES));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
