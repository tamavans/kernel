package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.MasMovilTarifTypeEnum;
import es.gossan.common.dto.app.pr.ServicioMasMovilPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.pr.mapper.ServicioMasMovilPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioMasMovilPRBusiness extends AdapterBasicBusiness<ServicioMasMovilPRDTO, ServicioMasMovilPRMapper>
        implements IServicioMasMovilPRBusiness {

    private static final long serialVersionUID = -8600413742655322184L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioMasMovilPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getRefMasMovil())) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_REFERENCIA_MASMOVIL_OBLIGATORIA));
            }

            if (dto.getIndTarifa() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_TIPO_TARIFA_OBLIGATORIA));
            }

            if (MasMovilTarifTypeEnum.of(dto.getIndTarifa()) == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_TIPO_TARIFA_NO_VALIDO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioMasMovilPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioMasMovilPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}