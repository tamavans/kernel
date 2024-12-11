package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.RuleException;

public class ValidarClientePilas extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    void validarFromaPago(ClienteCCDTO cliente) throws RuleException {
        // No quieren validar forma de pago
    }

}
