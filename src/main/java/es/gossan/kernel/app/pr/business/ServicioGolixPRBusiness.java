package es.gossan.kernel.app.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.ServicioGolixPRDTO;
import es.gossan.kernel.app.pr.mapper.ServicioGolixPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioGolixPRBusiness extends AdapterBasicBusiness<ServicioGolixPRDTO, ServicioGolixPRMapper> implements IServicioGolixPRBusiness {

    private static final long serialVersionUID = 140063097356177574L;

    @Override
    public void init() {
        // No hacemos nada

    }

    private void validar(ServicioGolixPRDTO dto) throws BusinessException {
        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Indique el servicio");
        }

        if (StringUtils.isBlank(dto.getTemplate()) && !dto.getbCatv() && !dto.getbIptv() && !dto.getbVoip() && !dto.getbCustom1()
                && !dto.getbCustom2() && !dto.getbCustom3()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "Indique algún valor: Template, CATV, IPTV, VOIP, Custom1, Custom2 o Custom3");
        }
    }

    @Override
    protected void beforeCreate(ServicioGolixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validar(dto);
    }

    @Override
    protected void beforeModify(ServicioGolixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validar(dto);
    }

    @Override
    public void modifyAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                modify(item);
            }
        }
    }

    @Override
    public void createAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                create(item);
            }
        }
    }

    @Override
    public void deleteAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                delete(item);
            }
        }
    }
}