package es.gossan.kernel.app.mk.business;

import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPaqueteGRPImpresionMKBusiness extends IBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException;
}
