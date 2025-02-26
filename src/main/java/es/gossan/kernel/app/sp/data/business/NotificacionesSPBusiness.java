package es.gossan.kernel.app.sp.data.business;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NotificacionesSPBusiness extends AdapterBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> implements INotificacionesSPBusiness {

    private static final long serialVersionUID = -9142901511168352007L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(NotificacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateNotificacion(dto);
    }

    @Override
    protected void beforeModify(NotificacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateNotificacion(dto);
    }

    private void validateNotificacion(NotificacionesSPDTO dto) throws RuleException, BusinessException {

        if ((dto.getInforme() == null || StringUtils.isBlank(dto.getInforme().getFichero()))
                && (dto.getPlantilla() == null || StringUtils.isBlank(dto.getPlantilla()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_REPORT_OR_TEMPLATE));
        }

        if (dto.getNumPag() != null && dto.getNumPag().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_NUMPAG));
        }
    }

    @Override
    public NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            dto.setIncluirNulos(Boolean.TRUE);
            List<NotificacionesSPDTO> list = doFind(dto);
            if (list != null && !list.isEmpty()) {
                Collections.sort(list, ComparatorNotificaciones.instance);
                return list.get(0);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return null;
    }

}
