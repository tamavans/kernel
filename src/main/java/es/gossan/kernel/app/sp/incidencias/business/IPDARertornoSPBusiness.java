package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import es.gossan.kernel.app.sp.incidencias.mapper.PDARertornoSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPDARertornoSPBusiness extends IBasicBusiness<PDARertornoSPDTO, PDARertornoSPMapper> {

    List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws BusinessException;
}