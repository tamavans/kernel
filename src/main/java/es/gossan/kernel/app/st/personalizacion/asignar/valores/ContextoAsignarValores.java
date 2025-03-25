package es.gossan.kernel.app.st.personalizacion.asignar.valores;

import java.util.Map;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.abonado.AsignarValoresAbonadoEmpty;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.clientes.AsignarValoresClienteEmpty;
import es.gossan.kernel.core.utils.GosSystemEnum;

public class ContextoAsignarValores {
    private Map<String, IAsignarValoresEntidades<ClienteCCDTO>> factoriesCliente;
    private Map<String, IAsignarValoresEntidades<AbonadosCCDTO>> factoriesAbonado;

    public IAsignarValoresEntidades<ClienteCCDTO> obtenerAsignadorValoresCliente() {
        IAsignarValoresEntidades<ClienteCCDTO> asignadorValores = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        asignadorValores = factoriesCliente.get(cliente);
        return (asignadorValores == null) ? new AsignarValoresClienteEmpty() : asignadorValores;
    }

    public IAsignarValoresEntidades<AbonadosCCDTO> obtenerAsignadorValoresAbonado() {
        IAsignarValoresEntidades<AbonadosCCDTO> asignadorValores = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        asignadorValores = factoriesAbonado.get(cliente);
        return (asignadorValores == null) ? new AsignarValoresAbonadoEmpty() : asignadorValores;
    }

    public Map<String, IAsignarValoresEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, IAsignarValoresEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public Map<String, IAsignarValoresEntidades<AbonadosCCDTO>> getFactoriesAbonado() {
        return factoriesAbonado;
    }

    public void setFactoriesAbonado(Map<String, IAsignarValoresEntidades<AbonadosCCDTO>> factoriesAbonado) {
        this.factoriesAbonado = factoriesAbonado;
    }

}
