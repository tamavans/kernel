package es.gossan.kernel.app.it.verifactu.business;

import java.util.Collections;
import java.util.List;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class DetectarAnomaliasRegistroEventoBusiness implements IDetectarAnomaliasRegistroBusiness<EventoVFDTO> {

    // TODO INFO evento.xml es de tipo es.aeat.eventossif.RegistroEvento

    @Override
    public boolean integridadHuella(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean integridadFirma(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroPosterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroPosterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        // TODO Pendiente de implementar

        // Si el registro no es el último
        // return true;
        // en otro caso
        // registroSiguiente = Buscar registro siguiente
        // return trazabilidadCadenaHuellaRegistroAnterior(registroSiguiente)

        return false;
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasRegistroPosterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public boolean trazabilidadFechasFutura(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return false; // TODO Pendiente de implementar
    }

    @Override
    public List<TipoAnomaliaEnum> verificar(EventoVFDTO evento) {
        return Collections.emptyList();
    }
}
