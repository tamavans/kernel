package es.gossan.kernel.app.ra.llamadas.business;

import java.util.Date;

import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaCableMovilRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaCableMovilRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILlamadaCableMovilRABusiness extends IBasicBusiness<LlamadaCableMovilRADTO, LlamadaCableMovilRAMapper> {

    Date findIniLlamada(LlamadaCableMovilRADTO dto) throws BusinessException;
}