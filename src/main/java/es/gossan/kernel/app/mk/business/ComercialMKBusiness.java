package es.gossan.kernel.app.mk.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.ComercialMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.mk.mapper.ComercialMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ComercialMKBusiness extends AdapterBasicBusiness<ComercialMKDTO, ComercialMKMapper> implements IComercialMKBusiness {

    private static final long serialVersionUID = 19462005097885998L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ComercialMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_NOMBRE));

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_PLAN));
    }

    @Override
    protected void beforeModify(ComercialMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_NOMBRE));

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_PLAN));
    }
}
