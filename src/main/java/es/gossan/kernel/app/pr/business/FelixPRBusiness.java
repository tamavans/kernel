package es.gossan.kernel.app.pr.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.FelixPRDTO;
import es.gossan.kernel.app.pr.mapper.FelixPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FelixPRBusiness extends AdapterBasicBusiness<FelixPRDTO, FelixPRMapper> implements IFelixPRBusiness {

    private static final long serialVersionUID = 7614313532415455276L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(FelixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(FelixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    private void validate(FelixPRDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getUrl())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_URL));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_TOKEN));
        }
    }
}
