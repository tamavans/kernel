package es.gossan.kernel.app.st.personalizacion.asignar.valores.clientes;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.IAsignarValoresEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignarValoresClienteEmpty implements IAsignarValoresEntidades<ClienteCCDTO> {

    @Override
    public void asignarValores(ClienteCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
