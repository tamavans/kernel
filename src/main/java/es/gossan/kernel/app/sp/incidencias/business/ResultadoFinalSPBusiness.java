package es.gossan.kernel.app.sp.incidencias.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.RelTipoResultadoSPDTO;
import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.sp.data.business.IRelTipoResultadoSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.ResultadoFinalSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ResultadoFinalSPBusiness extends AdapterBasicBusiness<ResultadoFinalSPDTO, ResultadoFinalSPMapper> implements IResultadoFinalSPBusiness {

    private static final long serialVersionUID = 8311899439482436567L;

    private IRelTipoResultadoSPBusiness relTipoResultadoSPBusiness;

    @Override
    public void init() {
        // no hacemos nada
    }

    @Override
    protected void beforeCreate(ResultadoFinalSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    @Override
    protected void beforeModify(ResultadoFinalSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    private void validarDTO(ResultadoFinalSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESULTADOS_INCIDENCIAS_VAL_NAME));
        }

        Long count = null;
        try {
            count = getDao().existe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (count != null && count.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESULTADOS_INCIDENCIAS_VAL_NAME_EXISTS));
        }

        if (dto.getTipos() != null && !dto.getTipos().isEmpty()) {
            for (TiposSPDTO t : dto.getTipos()) {
                if (t.getId() == null) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
                }
            }
        }
    }

    @Override
    protected void afterCreate(ResultadoFinalSPDTO dto, ResultadoFinalSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoResultadoSPBusiness.create(new RelTipoResultadoSPDTO(tipo, created));
        }
    }

    @Override
    protected void afterModify(ResultadoFinalSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        relTipoResultadoSPBusiness.delete(new RelTipoResultadoSPDTO(null, dto));
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoResultadoSPBusiness.create(new RelTipoResultadoSPDTO(tipo, dto));
        }
    }

    @Override
    protected void beforeDelete(ResultadoFinalSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_RESULTADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterDelete(ResultadoFinalSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        relTipoResultadoSPBusiness.delete(new RelTipoResultadoSPDTO(null, dto));
    }

    public void setRelTipoResultadoSPBusiness(IRelTipoResultadoSPBusiness relTipoResultadoSPBusiness) {
        this.relTipoResultadoSPBusiness = relTipoResultadoSPBusiness;
    }
}