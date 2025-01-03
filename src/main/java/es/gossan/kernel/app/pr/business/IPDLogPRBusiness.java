package es.gossan.kernel.app.pr.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.pr.mapper.IPDLogPRMapper;
import es.gossan.common.dto.app.pr.IPDLogPRDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IPDLogPRBusiness extends AdapterBasicBusiness<IPDLogPRDTO, IPDLogPRMapper> implements IIPDLogPRBusiness {

    private static final long serialVersionUID = 1772641254481507376L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IPDLogPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
    }
}
