package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.ServicioPTVFijoPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFijoPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioPTVFijoPRBusiness extends AdapterBasicBusiness<ServicioPTVFijoPRDTO, ServicioPTVFijoPRMapper>
        implements IServicioPTVFijoPRBusiness {

    private static final long serialVersionUID = 1510437650952223446L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioPTVFijoPRMapper servicioPTVFijoPRDAO) {
        super.setDao(servicioPTVFijoPRDAO);
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioPTVFijoPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FIJO_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            List<ServicioPTVFijoPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_FIJO_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVFijoPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}