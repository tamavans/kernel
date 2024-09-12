package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasAtributosSPBusiness extends IBasicBusiness<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper> {

    List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws BusinessException;
}