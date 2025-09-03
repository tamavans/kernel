package es.gossan.kernel.app.sp.data.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.RelTipoResultadoSPDTO;
import es.gossan.kernel.app.sp.data.mapper.RelTipoResultadoSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RelTipoResultadoSPBusiness extends AdapterBasicBusiness<RelTipoResultadoSPDTO, RelTipoResultadoSPMapper>
        implements IRelTipoResultadoSPBusiness {

    private static final long serialVersionUID = 8685947340268782395L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityModify(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void beforeFindById(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getResultado() == null || dto.getResultado().getId() == null || dto.getTipo() == null
                || dto.getTipo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeDelete(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
        }
    }
}
