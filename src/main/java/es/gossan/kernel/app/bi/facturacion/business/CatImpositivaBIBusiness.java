package es.gossan.kernel.app.bi.facturacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.CatImpositivaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CatImpositivaBIBusiness extends AdapterBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> implements ICatImpositivaBIBusiness {

    private static final long serialVersionUID = -6078333675004566442L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha implementado esta operación");
    }

    @Override
    protected void beforeDelete(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha implementado esta operación");
    }

    @Override
    protected void beforeModify(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha implementado esta operación");
    }
}
