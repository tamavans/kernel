package es.gossan.kernel.app.st.personalizacion.validaciones;

import java.util.Map;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.st.personalizacion.validaciones.abonado.ValidarAbonadoEmpty;
import es.gossan.kernel.app.st.personalizacion.validaciones.clientes.ValidarClienteEmpty;
import es.gossan.kernel.core.ISystemConfig;

public class ContextoValidacion {
    private ISystemConfig systemConfig;

    private Map<String, IValidarEntidades<ClienteCCDTO>> factoriesCliente;
    private Map<String, IValidarEntidades<AbonadosCCDTO>> factoriesAbonado;

    public IValidarEntidades<ClienteCCDTO> obtenerValidadorCliente() {
        IValidarEntidades<ClienteCCDTO> validador = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        validador = factoriesCliente.get(cliente);
        return (validador == null) ? new ValidarClienteEmpty() : validador;
    }

    public IValidarEntidades<AbonadosCCDTO> obtenerValidadorAbonado() {
        IValidarEntidades<AbonadosCCDTO> validador = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        validador = factoriesAbonado.get(cliente);
        return (validador == null) ? new ValidarAbonadoEmpty() : validador;
    }

    public Map<String, IValidarEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, IValidarEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public Map<String, IValidarEntidades<AbonadosCCDTO>> getFactoriesAbonado() {
        return factoriesAbonado;
    }

    public void setFactoriesAbonado(Map<String, IValidarEntidades<AbonadosCCDTO>> factoriesAbonado) {
        this.factoriesAbonado = factoriesAbonado;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }

}
