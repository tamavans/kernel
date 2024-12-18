package es.gossan.kernel.app.it.verifactu.business;

import java.util.Collections;
import java.util.List;

import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class DetectarAnomaliasRegistroFacturacionBusiness implements IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> {

    // TODO INFO registro.xml puede ser de tipo es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAltaTypeWrapper o
    // es.gossan.it.eaet.verifacu.wrapper.RegistroFacturacionAnulacionTypeWrapper

    @Override
    public boolean integridadHuella(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean integridadFirma(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar. Obligatorio integridad para procesos de requerimiento y registros.
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroPosterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroPosterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        // TODO Pendiente de implementar

        // Si el registro no es el último
        // return true;
        // en otro caso
        // registroSiguiente = Buscar registro siguiente
        // return trazabilidadCadenaHuellaRegistroAnterior(registroSiguiente)

        return false;
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasRegistroPosterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasFutura(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public List<TipoAnomaliaEnum> verificar(RegistroVFDTO registro) {
        return Collections.emptyList();
    }
}
