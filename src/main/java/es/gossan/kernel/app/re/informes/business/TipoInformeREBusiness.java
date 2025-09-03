package es.gossan.kernel.app.re.informes.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.re.informes.TipoInformeREDTO;
import es.gossan.kernel.app.re.informes.mapper.TipoInformeREMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoInformeREBusiness extends AdapterBasicBusiness<TipoInformeREDTO, TipoInformeREMapper> implements ITipoInformeREBusiness {

    private static final long serialVersionUID = -7179667854211904912L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateRE(dto);
    }

    @Override
    protected void beforeModify(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateRE(dto);
    }

    private void validateRE(TipoInformeREDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_TIPO_VAL_NAME));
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
    protected void beforeDelete(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TIP_INF));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
