package es.gossan.kernel.app.st.personalizacion.acciones;

import java.util.Map;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.st.personalizacion.acciones.clientes.PersonalizarClienteEmpty;
import es.gossan.kernel.core.ISystemConfig;

public class ContextoAccionesNuevasEntidades {
    private ISystemConfig systemConfig;

    private Map<String, IAccionesEntidades<ClienteCCDTO>> factoriesCliente;

    public IAccionesEntidades<ClienteCCDTO> obtenerPersonalizadorCliente() {
        IAccionesEntidades<ClienteCCDTO> personalizadorCliente = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        personalizadorCliente = factoriesCliente.get(cliente);
        return (personalizadorCliente == null) ? new PersonalizarClienteEmpty() : personalizadorCliente;
    }

    public Map<String, IAccionesEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, IAccionesEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }
}
