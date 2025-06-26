package es.gossan.kernel.app.st.personalizacion.acciones.clientes;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.entidades.IPersonalizarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PersonalizarClienteEmpty implements IPersonalizarEntidades<ClienteCCDTO> {

    @Override
    public void personalizar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        // No hacemos nada
    }

}
