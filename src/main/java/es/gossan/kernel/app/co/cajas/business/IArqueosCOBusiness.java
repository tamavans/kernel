package es.gossan.kernel.app.co.cajas.business;

import java.util.List;

import es.gossan.kernel.app.co.cajas.mapper.ArqueosCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IArqueosCOBusiness extends IBasicBusiness<ArqueosCODTO, ArqueosCOMapper> {

    List<ArqueosCODTO> obtenerMonedasArqueo() throws BusinessException;
}