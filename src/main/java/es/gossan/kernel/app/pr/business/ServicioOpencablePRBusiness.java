package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.pr.mapper.ServicioOpencablePRMapper;
import es.gossan.common.dto.app.pr.OpencableServicioTipoEnum;
import es.gossan.common.dto.app.pr.ServicioOpencablePRDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioOpencablePRBusiness extends AdapterBasicBusiness<ServicioOpencablePRDTO, ServicioOpencablePRMapper>
        implements IServicioOpencablePRBusiness {

    private static final long serialVersionUID = 2417216716588653809L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioOpencablePRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_OPENCABLE_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (dto.getIdOpencable() == null || dto.getIdOpencable() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_OPENCABLE_VALIDACION_ID_OPENCABLE_OBLIGATORIO));
            }

            if (dto.getIndTipo() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "IndTipo es obligatorio");
            }

            if (OpencableServicioTipoEnum.of(dto.getIndTipo()) == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "IndTipo no válido");
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioOpencablePRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_OPENCABLE_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioOpencablePRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}