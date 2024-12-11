package es.gossan.kernel.app.st.personalizacion.asignar.valores;

import java.util.Map;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.abonado.AsignarValoresAbonadoImpl;
import es.gossan.kernel.core.utils.GosSystemEnum;

public class ContextoAsignarValores {
    private Map<String, AsignarValoresEntidades<ClienteCCDTO>> factoriesCliente;
    private Map<String, AsignarValoresEntidades<AbonadosCCDTO>> factoriesAbonado;

    public AsignarValoresEntidades<ClienteCCDTO> obtenerAsignadorValoresCliente() {
        AsignarValoresEntidades<ClienteCCDTO> asignadorValores = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        asignadorValores = factoriesCliente.get(cliente);
        return (asignadorValores == null) ? factoriesCliente.get("generico") : asignadorValores;
    }

    public AsignarValoresEntidades<AbonadosCCDTO> obtenerAsignadorValoresAbonado() {
        AsignarValoresEntidades<AbonadosCCDTO> asignadorValores = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        asignadorValores = factoriesAbonado.get(cliente);
        return (asignadorValores == null) ? new AsignarValoresAbonadoImpl() : asignadorValores;
    }

    public Map<String, AsignarValoresEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, AsignarValoresEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public Map<String, AsignarValoresEntidades<AbonadosCCDTO>> getFactoriesAbonado() {
        return factoriesAbonado;
    }

    public void setFactoriesAbonado(Map<String, AsignarValoresEntidades<AbonadosCCDTO>> factoriesAbonado) {
        this.factoriesAbonado = factoriesAbonado;
    }

}
