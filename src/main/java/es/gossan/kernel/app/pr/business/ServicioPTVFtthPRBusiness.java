package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.ServicioPTVFtthPRDTO;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFtthPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioPTVFtthPRBusiness extends AdapterBasicBusiness<ServicioPTVFtthPRDTO, ServicioPTVFtthPRMapper>
        implements IServicioPTVFtthPRBusiness {

    private static final long serialVersionUID = -699855968616746794L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioPTVFtthPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getIdPTV())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_ID_PTV_OBLIGATORIO));
            }

            List<ServicioPTVFtthPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FTTH_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVFtthPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}
