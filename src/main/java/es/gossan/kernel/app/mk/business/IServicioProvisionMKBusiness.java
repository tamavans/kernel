package es.gossan.kernel.app.mk.business;

import java.util.List;

import es.gossan.kernel.app.mk.mapper.ServicioProvisionMKMapper;
import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IServicioProvisionMKBusiness extends IBasicBusiness<ServicioProvisionMKDTO, ServicioProvisionMKMapper> {

    List<ServicioProvisionMKDTO> findByPaquetes(ServicioProvisionMKDTO list) throws BusinessException;
}