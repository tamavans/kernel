package es.gossan.kernel.app.st.personalizacion.entidades;

import java.util.Map;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.st.personalizacion.acciones.clientes.PersonalizarClienteEmpty;
import es.gossan.kernel.core.ISystemConfig;

public class ContextoPersonalizacionEntidades {
    private ISystemConfig systemConfig;

    private Map<String, IPersonalizarEntidades<ClienteCCDTO>> factoriesCliente;

    public IPersonalizarEntidades<ClienteCCDTO> obtenerPersonalizadorCliente() {
        IPersonalizarEntidades<ClienteCCDTO> personalizadorCliente = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        personalizadorCliente = factoriesCliente.get(cliente);
        return (personalizadorCliente == null) ? new PersonalizarClienteEmpty() : personalizadorCliente;
    }

    public Map<String, IPersonalizarEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, IPersonalizarEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }
}
