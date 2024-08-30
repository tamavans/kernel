package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteAgrupacionesMKBusiness extends AdapterBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper>
        implements IPaqueteAgrupacionesMKBusiness {

    private static final long serialVersionUID = 7954104494979334246L;

    private IAgrupacionesMKBusiness agrupacionesMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el paquete");
        }

        if (dto.getAgrupacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado la agrupación");
        }

        if (dto.getAgrupacion().getId() == null) {
            agrupacionesMKBusiness.create(dto.getAgrupacion());
        }
    }

    public void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException {
        if (dto == null || dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parmaetros");
        }

        try {
            getDao().borrarPorPaquete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }
}