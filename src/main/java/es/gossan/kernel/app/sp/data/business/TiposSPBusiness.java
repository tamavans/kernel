package es.gossan.kernel.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.kernel.app.sp.data.mapper.TiposSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TiposSPBusiness extends AdapterBasicBusiness<TiposSPDTO, TiposSPMapper> implements ITiposSPBusiness {

    private static final long serialVersionUID = -4853842891153490615L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(TiposSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateTiposSP(dto);
    }

    @Override
    protected void beforeModify(TiposSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateTiposSP(dto);
    }

    @Override
    protected void beforeDelete(TiposSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TIPOS));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validateTiposSP(TiposSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TIPOS_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
