package es.gossan.kernel.app.cc.clientes.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;
import es.gossan.kernel.app.cc.clientes.mapper.TipoIdentificadorCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoIdentificadorCCBusiness extends AdapterBasicBusiness<TipoIdentificadorCCDTO, TipoIdentificadorCCMapper>
        implements ITipoIdentificadorCCBusiness {

    private static final long serialVersionUID = -6782199784980552796L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeDelete(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeModify(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se a implementado esta funcionalidad");
    }

}