package es.gossan.kernel.app.pr.business;

import java.util.Map;

import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;
import es.gossan.kernel.app.pr.mapper.ServiciosAteneaPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IServiciosAteneaPRBusiness extends IBasicBusiness<ServiciosAteneaPRDTO, ServiciosAteneaPRMapper> {

    Map<Long, ServiciosAteneaPRDTO> mapServicicesByPackage(long codPaquete) throws BusinessException;
}
