package es.gossan.kernel.app.ge.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.kernel.app.ge.data.mapper.MotivosOperGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MotivosOperGEBusiness extends AdapterBasicBusiness<MotivosOperGEDTO, MotivosOperGEMapper> implements IMotivosOperGEBusiness {

    private static final long serialVersionUID = 4779799704187143214L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(MotivosOperGEDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getOperacion() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_OPERACION)));
            }

            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_MOTIVO)));
            } else {
                dto.setName(dto.getName().trim());
            }

            if (dto.getVisible() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_VISIBLE)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(MotivosOperGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(MotivosOperGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(MotivosOperGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}