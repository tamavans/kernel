package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPRDTO;
import es.gossan.kernel.app.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioMasmovilExternalClientPRBusiness
        extends AdapterBasicBusiness<ServicioMasmovilExternalClientPRDTO, ServicioMasmovilExternalClientPRMapper>
        implements IServicioMasmovilExternalClientPRBusiness {

    private static final long serialVersionUID = -7031297512140471389L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodPaquete() == null || dto.getCodPaquete() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_PAQUETE_OBLIGATORIO));
            }

            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_SERVICIO_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getPackageId())) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_ID_OBLIGATORIO));
            }

            if (dto.getPackageType() == null) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_TYPE_OBLIGATORIO));
            }

            List<ServicioMasmovilExternalClientPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}
