package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.RangoComisionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RangoComisionesMKBusiness extends AdapterBasicBusiness<RangoComisionesMKDTO, RangoComisionesMKMapper>
        implements IRangoComisionesMKBusiness {

    private static final long serialVersionUID = -4251218915785763873L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(RangoComisionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(RangoComisionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(RangoComisionesMKDTO dto) throws RuleException, BusinessException {
        if (dto.getIndTipo() == null || dto.getIndTipo().intValue() <= 0)
            dto.setIndTipo(Constantes.RangoComisiones.IMPORTE);

        if (dto.getNumMin() == null || dto.getNumMin() < 0) {
            // El campo mínimo es obligatorio y debe ser mayor o igual a 0
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_MIN));
        }

        if (dto.getNumMax() != null) {
            if (dto.getNumMax() < 0) {
                // El campo máx debe ser mayor que 0
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_MAX));
            }
            if (dto.getNumMin().longValue() > dto.getNumMax().longValue()) {
                // el campo max no puede ser inferior a al campo mínimo
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_MAX_INF));
            }
        }

        if (dto.getNumImporte() == null || dto.getNumImporte() < 0) {
            if (dto.getIndTipo().intValue() == Constantes.RangoComisiones.PORCENTAJE)
                // el importe es obligatorio y debe ser mayor que 0
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_PORCENTAJE));
            else
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_IMP));
        } else {
            if (dto.getIndTipo().intValue() == Constantes.RangoComisiones.PORCENTAJE && dto.getNumImporte() > 100) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_PORCENTAJE));
            }
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_RANGO_VALIDAR_RANGO));
            }
        } catch (RuleException re) {
            throw re;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

}