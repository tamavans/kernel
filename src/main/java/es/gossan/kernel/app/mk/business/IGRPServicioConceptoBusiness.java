package es.gossan.kernel.app.mk.business;

import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.kernel.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IGRPServicioConceptoBusiness extends IBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper> {

    GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException;
}