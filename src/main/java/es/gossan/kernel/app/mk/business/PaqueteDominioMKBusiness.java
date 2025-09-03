package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.PaqueteDominioMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteDominioMKBusiness extends AdapterBasicBusiness<PaqueteDominioMKDTO, PaqueteDominioMKMapper> implements IPaqueteDominioMKBusiness {

    private static final long serialVersionUID = -789706639373916600L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(PaqueteDominioMKDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_DOMINIO_MK_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002, "paquete");

        if (dto.getDominio() == null)
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002, "dominio");
    }

    @Override
    protected void beforeDelete(PaqueteDominioMKDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_DOMINIO_MK_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getDominio() == null && (dto.getPaquete() == null || dto.getPaquete().getId() == null))
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
    }
}