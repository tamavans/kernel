package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.pr.mapper.Libro340PRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class Libro340PRBusiness extends AdapterBasicBusiness<Libro340PRDTO, Libro340PRMapper> implements ILibro340PRBusiness {

    private static final long serialVersionUID = 1772641254481507376L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(Libro340PRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
    }

    @Override
    protected void beforeModify(Libro340PRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
    }

    @Override
    public Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException {
        if (dto == null || dto.getEjercicio() == null || dto.getPeriodo() == null || dto.getEjercicio().intValue() <= 0
                || dto.getPeriodo().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().consultaSecuencia(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}