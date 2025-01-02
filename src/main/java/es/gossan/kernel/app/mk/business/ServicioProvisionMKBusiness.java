package es.gossan.kernel.app.mk.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.mk.mapper.ServicioProvisionMKMapper;
import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioProvisionMKBusiness extends AdapterBasicBusiness<ServicioProvisionMKDTO, ServicioProvisionMKMapper>
        implements IServicioProvisionMKBusiness {

    private static final long serialVersionUID = 4357293960211394761L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(ServicioProvisionMKDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null || dto.getProvision() == null
                || dto.getProvision().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(ServicioProvisionMKDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null || dto.getProvision() == null
                    || dto.getProvision().getId() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
            }
        }
    }

    @Override
    protected void beforeDelete(ServicioProvisionMKDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null || dto.getProvision() == null
                    || dto.getProvision().getId() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
            }
        }
    }

    @Override
    public List<ServicioProvisionMKDTO> findByPaquetes(ServicioProvisionMKDTO dto) throws BusinessException {
        if (dto == null || dto.getFiltroPaquetes() == null || dto.getFiltroPaquetes().isEmpty()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }
        try {
            return getDao().findByPaquetes(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e.getMessage());
        }
    }

}