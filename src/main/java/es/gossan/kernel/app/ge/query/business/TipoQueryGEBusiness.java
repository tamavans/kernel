package es.gossan.kernel.app.ge.query.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.query.TipoQueryGEDTO;
import es.gossan.kernel.app.ge.query.mapper.TipoQueryGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoQueryGEBusiness extends AdapterBasicBusiness<TipoQueryGEDTO, TipoQueryGEMapper> implements ITipoQueryGEBusiness {

    private static final long serialVersionUID = 618771758260293441L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(TipoQueryGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(TipoQueryGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(TipoQueryGEDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_TIPO_QUERY_VALIDAR_NOMBRE));
        }
    }
}