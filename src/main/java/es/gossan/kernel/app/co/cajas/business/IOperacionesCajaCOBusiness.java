package es.gossan.kernel.app.co.cajas.business;

import es.gossan.kernel.app.co.cajas.mapper.OperacionesCajaCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IOperacionesCajaCOBusiness extends IBasicBusiness<OperacionesCajaCODTO, OperacionesCajaCOMapper> {

    double calcularTotalEnCaja(OperacionesCajaCODTO dto) throws BusinessException;
}