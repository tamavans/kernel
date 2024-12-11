package es.gossan.kernel.app.st.personalizacion.validaciones;

import java.util.Map;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.validaciones.abonado.ValidarAbonadoImpl;
import es.gossan.kernel.core.utils.GosSystemEnum;

public class ContextoValidacion {
    private Map<String, ValidarEntidades<ClienteCCDTO>> factoriesCliente;
    private Map<String, ValidarEntidades<AbonadosCCDTO>> factoriesAbonado;

    public ValidarEntidades<ClienteCCDTO> obtenerValidadorCliente() {
        ValidarEntidades<ClienteCCDTO> validador = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        validador = factoriesCliente.get(cliente);
        return (validador == null) ? factoriesCliente.get("generico") : validador;
    }

    public ValidarEntidades<AbonadosCCDTO> obtenerValidadorAbonado() {
        ValidarEntidades<AbonadosCCDTO> validador = null;
        String cliente = GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID);
        validador = factoriesAbonado.get(cliente);
        return (validador == null) ? new ValidarAbonadoImpl() : validador;
    }

    public Map<String, ValidarEntidades<ClienteCCDTO>> getFactoriesCliente() {
        return factoriesCliente;
    }

    public void setFactoriesCliente(Map<String, ValidarEntidades<ClienteCCDTO>> factoriesCliente) {
        this.factoriesCliente = factoriesCliente;
    }

    public Map<String, ValidarEntidades<AbonadosCCDTO>> getFactoriesAbonado() {
        return factoriesAbonado;
    }

    public void setFactoriesAbonado(Map<String, ValidarEntidades<AbonadosCCDTO>> factoriesAbonado) {
        this.factoriesAbonado = factoriesAbonado;
    }

}
