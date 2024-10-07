package es.gossan.kernel.app.mk.business;

import java.util.List;

import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.kernel.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPaquetesMKBusiness extends IBasicBusiness<PaquetesMKDTO, PaquetesMKMapper> {

    List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws ApiException, BusinessException;
}
