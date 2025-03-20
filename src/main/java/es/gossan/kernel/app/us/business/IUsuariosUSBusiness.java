package es.gossan.kernel.app.us.business;

import es.gossan.common.dto.app.us.UsuarioUSDTO;
import es.gossan.kernel.app.us.mapper.UsuariosUSMapper;
import es.gossan.kernel.core.IBasicBusiness;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. *
 * 
 * * @author jmsanchezmartagon *
 */

public interface IUsuariosUSBusiness extends IBasicBusiness<UsuarioUSDTO, UsuariosUSMapper> {

    void save(UsuarioUSDTO dto);
}