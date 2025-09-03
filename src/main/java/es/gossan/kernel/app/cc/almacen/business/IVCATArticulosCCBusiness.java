package es.gossan.kernel.app.cc.almacen.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCATArticulosCCMapper;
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
public class IVCATArticulosCCBusiness extends AdapterBasicBusiness<IVCATArticulosCCDTO, IVCATArticulosCCMapper> implements IIVCATArticulosCCBusiness {

    private static final long serialVersionUID = -6996513674855617247L;

    private static final String NAME = "name";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(IVCATArticulosCCDTO dto) throws ApiException, RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new ApiException(ClassIdEnum.CLASS_IV_CAT_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);
        }

        Long count = null;
        try {
            count = getDao().exists(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (count != null && count.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
        }
    }

    @Override
    protected void beforeDelete(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        Long count = null;
        try {
            count = getDao().isUsed(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (count != null && count.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_DEL_IN_USE));
        }
    }
}
