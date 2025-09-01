package es.gossan.kernel.app.sp.incidencias.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.SubIncidenciaSPDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.sp.incidencias.mapper.SubIncidenciaSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SubIncidenciaSPBusiness extends AdapterBasicBusiness<SubIncidenciaSPDTO, SubIncidenciaSPMapper> implements ISubIncidenciaSPBusiness {

    private static final long serialVersionUID = -8508291810411179201L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(SubIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getCodSubIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }
}