package es.gossan.kernel.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.RelTipoTrabajoSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.kernel.app.sp.data.mapper.TrabajosSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TrabajosSPBusiness extends AdapterBasicBusiness<TrabajosSPDTO, TrabajosSPMapper> implements ITrabajosSPBusiness {

    private static final long serialVersionUID = -2437156585201836796L;

    private IRelTipoTrabajoSPBusiness relTipoTrabajoSPBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void beforeModify(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void beforeDelete(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TRABAJOS));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterCreate(TrabajosSPDTO dto, TrabajosSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, created));
        }
    }

    @Override
    protected void afterModify(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, dto));
        }
    }

    @Override
    protected void afterDelete(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
    }

    private void validateTrabajos(TrabajosSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_DEF));
        }

        if (dto.getPresetTime() != null && dto.getPresetTime().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_PRESETTIME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (dto.getTipos() != null && !dto.getTipos().isEmpty()) {
            for (TiposSPDTO t : dto.getTipos()) {
                if (t.getId() == null) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
                }
            }
        }
    }

    public void setRelTipoTrabajoSPBusiness(IRelTipoTrabajoSPBusiness relTipoTrabajoSPBusiness) {
        this.relTipoTrabajoSPBusiness = relTipoTrabajoSPBusiness;
    }
}
