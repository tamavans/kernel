package es.gossan.kernel.app.pr.business;

import java.util.Date;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.kernel.app.pr.mapper.AccionesProgramadasPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionesProgramadasPRBusiness extends AdapterBasicBusiness<AccionesProgramadasPRDTO, AccionesProgramadasPRMapper>
        implements IAccionesProgramadasPRBusiness {

    private static final long serialVersionUID = -4946769645247439766L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AccionesProgramadasPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }
    }
}