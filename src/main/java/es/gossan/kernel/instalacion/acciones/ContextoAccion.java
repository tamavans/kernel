package es.gossan.kernel.instalacion.acciones;

import java.util.Map;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.core.ISystemConfig;

public class ContextoAccion {
    private ISystemConfig systemConfig;

    private Map<String, AccionEntidades<AbonadosCCDTO>> factoriesAltaAbonado;
    private Map<String, AccionEntidades<AbonadosCCDTO>> factoriesBajaAbonado;

    public AccionEntidades<AbonadosCCDTO> obtenerAccionAlta() {
        AccionEntidades<AbonadosCCDTO> validador = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        validador = factoriesAltaAbonado.get(cliente);
        return (validador == null) ? factoriesAltaAbonado.get("generico") : validador;
    }

    public AccionEntidades<AbonadosCCDTO> obtenerAccionBaja() {
        AccionEntidades<AbonadosCCDTO> validador = null;
        String cliente = systemConfig.value(Constantes.SystemConfig.CLIENTE_ID);
        validador = factoriesBajaAbonado.get(cliente);
        return (validador == null) ? factoriesBajaAbonado.get("generico") : validador;
    }

    public Map<String, AccionEntidades<AbonadosCCDTO>> getFactoriesAltaAbonado() {
        return factoriesAltaAbonado;
    }

    public void setFactoriesAltaAbonado(Map<String, AccionEntidades<AbonadosCCDTO>> factoriesAltaAbonado) {
        this.factoriesAltaAbonado = factoriesAltaAbonado;
    }

    public Map<String, AccionEntidades<AbonadosCCDTO>> getFactoriesBajaAbonado() {
        return factoriesBajaAbonado;
    }

    public void setFactoriesBajaAbonado(Map<String, AccionEntidades<AbonadosCCDTO>> factoriesBajaAbonado) {
        this.factoriesBajaAbonado = factoriesBajaAbonado;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }
}
