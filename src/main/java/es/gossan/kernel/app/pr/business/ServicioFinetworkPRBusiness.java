package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.pr.mapper.ServicioFinetworkPRMapper;
import es.gossan.common.dto.app.pr.ServicioFinetworkPRDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioFinetworkPRBusiness extends AdapterBasicBusiness<ServicioFinetworkPRDTO, ServicioFinetworkPRMapper>
        implements IServicioFinetworkPRBusiness {

    private static final long serialVersionUID = 3874371074427465368L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioFinetworkPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (dto.getIdFinetwork() == null || dto.getIdFinetwork() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_PRODUCTO_FINETWORK_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioFinetworkPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioFinetworkPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}