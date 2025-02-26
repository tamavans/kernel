package es.gossan.kernel.app.cl.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;
import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cl.mapper.AsistenteCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsistenteCLBusiness extends AdapterBasicBusiness<AsistenteCLDTO, AsistenteCLMapper> implements IAsistenteCLBusiness {

    private static final long serialVersionUID = -7204041567652778830L;

    private IPantallaCLBusiness pantallaCLBusiness;
    private IAsistenteAsignacionesCLBusiness asistenteAsignacionesCLBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(AsistenteCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            dto = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        /*
         * Elimino las asignaciones asociadas al asistente
         */
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsistenteAsignacionesCLDTO item : dto.getAsignaciones()) {
                asistenteAsignacionesCLBusiness.delete(item);
            }
        }
    }

    @Override
    protected void afterDelete(AsistenteCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        pantallaCLBusiness.deleteAll(dto.getId());
    }

    private void tratarAsignaciones(AsistenteCLDTO dto) throws BusinessException, RuleException, ApiException {
        List<AsistenteAsignacionesCLDTO> listAsistenteAsignacionesCLDTO;

        // Busco las asignaciones del asistente
        listAsistenteAsignacionesCLDTO = asistenteAsignacionesCLBusiness.find(new AsistenteAsignacionesCLDTO(dto.getId(), null));

        // Elimino las asignaciones del asistente
        for (AsistenteAsignacionesCLDTO item : listAsistenteAsignacionesCLDTO) {
            asistenteAsignacionesCLBusiness.delete(item);
        }

        // Creo las nuevas asignaciones
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsistenteAsignacionesCLDTO item : dto.getAsignaciones()) {

                item.setCodAsistente(dto.getId());

                item = asistenteAsignacionesCLBusiness.create(item);
            }
        }
    }

    private boolean nombreUnico(AsistenteCLDTO dto) throws BusinessException {
        try {
            return !getDao().nombreUnico(dto).isEmpty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validatedBefore(AsistenteCLDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));

        if (nombreUnico(dto)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASISTENTE_NOMBRE_DUPLICADO));
        }
    }

    @Override
    protected void beforeCreate(AsistenteCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validatedBefore(dto);
    };

    @Override
    protected void beforeModify(AsistenteCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validatedBefore(dto);
    }

    @Override
    protected void afterCreate(AsistenteCLDTO dto, AsistenteCLDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        this.tratarAsignaciones(dto);
    }

    @Override
    protected void afterModify(AsistenteCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        this.tratarAsignaciones(dto);
    }

    @Override
    public void actualizarPantallaInicio(AsistenteCLDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().actualizarPantallaInicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public final void setPantallaCLBusiness(IPantallaCLBusiness pantallaCLBusiness) {
        this.pantallaCLBusiness = pantallaCLBusiness;
    }

    public final void setAsistenteAsignacionesCLBusiness(IAsistenteAsignacionesCLBusiness asistenteAsignacionesCLBusiness) {
        this.asistenteAsignacionesCLBusiness = asistenteAsignacionesCLBusiness;
    }
}