package es.gossan.kernel.app.mk.business;

import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPaqueteAgrupacionesMKBusiness extends IBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper> {

    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException;
}
