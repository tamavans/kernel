package es.gossan.kernel.app.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;
import es.gossan.kernel.app.pr.mapper.FelixTemplatePRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FelixTemplatePRBusiness extends AdapterBasicBusiness<FelixTemplatePRDTO, FelixTemplatePRMapper> implements IFelixTemplatePRBusiness {

    private static final long serialVersionUID = 6758421450468727469L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(FelixTemplatePRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(FelixTemplatePRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    public void saveAll(List<FelixTemplatePRDTO> list) throws BusinessException, RuleException {

        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                validar(d);
            }
        }

        try {
            getDao().deleteAll(null);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e.getMessage());
        }

        // creamos
        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                try {
                    doCreate(d);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e.getMessage());
                }
            }
        }
    }

    private void validar(FelixTemplatePRDTO dto) throws RuleException {
        if (dto.getId() == null) {
            throw new RuleException("Es obligatorio informar el código de la plantilla");
        }
        if (StringUtils.isBlank(dto.getFelixName())) {
            throw new RuleException("Es obligatorio informar el nombre de la plantilla en felix");
        }
    }
}
