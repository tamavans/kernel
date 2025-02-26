package es.gossan.kernel.app.ge.direccion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.kernel.app.ge.direccion.mapper.CodigoPostalGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CodigoPostalGEBusiness extends AdapterBasicBusiness<CodigoPostalGEDTO, CodigoPostalGEMapper> implements ICodigoPostalGEBusiness {

    private static final long serialVersionUID = 1027306240093385186L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    private void validate(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getCodPostal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_POSTAL_VAL_COD_POSTAL));
        }

        if (dto.getLocalidadGEDTO() == null || dto.getLocalidadGEDTO().getId() == null || dto.getLocalidadGEDTO().getId() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_POSTAL_VAL_LOCALIDAD));
        }
    }
}
