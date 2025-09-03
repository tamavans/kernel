package es.gossan.kernel.app.ge.direccion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.CallCallesCCDTO;
import es.gossan.kernel.app.ge.direccion.mapper.CallCallesCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CallCallesCCBusiness extends AdapterBasicBusiness<CallCallesCCDTO, CallCallesCCMapper> implements ICallCallesCCBusiness {

    private static final long serialVersionUID = 818917199501383871L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CallCallesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_CALL_CALLES_CC_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CALL_CALLES_FIELD_NAME);

        if (nombreUnico(dto))
            throw new RuleException(ClassIdEnum.CLASS_CALL_CALLES_CC_BUSINESS, GenericErrorEnum.ERROR_0013);
    }

    private boolean nombreUnico(CallCallesCCDTO dto) throws BusinessException {
        try {
            Long value = getDao().nombreUnico(dto);
            return (value != null && value.longValue() > 0);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(CallCallesCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_CALL_CALLES_CC_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CALL_CALLES_FIELD_NAME);
    }
}