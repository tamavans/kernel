package es.gossan.kernel.app.it.verifactu.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.w3c.dom.Document;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XmlSignature;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.eventossif.RegistroEvento;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import jakarta.xml.bind.JAXBException;

public class DetectarAnomaliasRegistroEventoBusiness implements IDetectarAnomaliasRegistroBusiness<EventoVFDTO> {

    @Autowired
    IEventosVFBusiness eventosVFBusiness;

    private static final String ID = "id";
    private static final String PROCESO = "proceso";
    private static final String XML = "xml";
    private static final String FECHA = "fecha";

    @Override
    public boolean integridadHuella(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getXml() == null || evento.getXml().trim().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, XML);

        try {
            return huellaCalculadaCoincideConHuellaEvento(evento);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    private boolean huellaCalculadaCoincideConHuellaEvento(EventoVFDTO evento) throws JAXBException {
        RegistroEvento registroEvento = XMLUtils.convertStringToObject(evento.getXml(), RegistroEvento.class);
        String huellaCalculada = GeneradorHuella.calcularHuellaEvento(registroEvento);
        String huellaEvento = registroEvento.getEvento().getHuellaEvento();

        return huellaCalculada.equals(huellaEvento);
    }

    @Override
    public boolean integridadFirma(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getXml() == null || evento.getXml().trim().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, XML);

        if (evento.getProceso() != null && VerifactuProcesoEnum.fromValue(evento.getProceso().getValue()) == VerifactuProcesoEnum.REMISION) {
            return true;
        }

        try {
            Document registroDocument = XMLUtils.convertStringToDocument(evento.getXml().trim());
            return XmlSignature.validate(registroDocument);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esPrimerEvento(evento)) {
            return true;
        } else {
            return hayEventoAnterior(evento);
        }
    }

    private boolean esPrimerEvento(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        EventoVFDTO primerEvento = eventosVFBusiness.getFirst(evento);
        return primerEvento != null && primerEvento.getId().equals(evento.getId());
    }

    private boolean hayEventoAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return evento.getEventoAnterior() != null && eventosVFBusiness.findById(evento.getEventoAnterior()) != null;
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroSiguiente(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esUltimoEvento(evento)) {
            return true;
        } else {
            return hayEventoSiguiente(evento);
        }
    }

    private boolean esUltimoEvento(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        EventoVFDTO ultimoEvento = eventosVFBusiness.getLast(evento);
        return ultimoEvento != null && ultimoEvento.getId().equals(evento.getId());
    }

    private boolean hayEventoSiguiente(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        return evento.getEventoSiguiente() != null && eventosVFBusiness.findById(evento.getEventoSiguiente()) != null;
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esPrimerEvento(evento)) {
            return true;
        }

        if (evento.getEventoAnterior() == null) {
            return false;
        }

        EventoVFDTO eventoAnterior = eventosVFBusiness.findById(evento.getEventoAnterior());

        if (eventoAnterior == null) {
            return false;
        }

        try {
            return huellaCalculadaCoincideConHuellaEvento(eventoAnterior);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esUltimoEvento(evento)) {
            return true;
        }

        if (evento.getEventoSiguiente() == null) {
            return false;
        }

        EventoVFDTO eventoSiguiente = eventosVFBusiness.findById(evento.getEventoSiguiente());

        if (eventoSiguiente == null) {
            return false;
        }

        try {
            return huellaCalculadaCoincideConHuellaEvento(eventoSiguiente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadFechasRegistroAnterior(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (evento.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        if (esPrimerEvento(evento)) {
            return true;
        }

        if (evento.getEventoAnterior() == null) {
            return false;
        }

        EventoVFDTO eventoAnterior = eventosVFBusiness.findById(evento.getEventoAnterior());

        if (eventoAnterior == null) {
            return false;
        }

        return evento.getFecha().after(eventoAnterior.getFecha());
    }

    @Override
    public boolean trazabilidadFechasRegistroSiguiente(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (evento.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        if (esUltimoEvento(evento)) {
            return true;
        }

        if (evento.getEventoSiguiente() == null) {
            return false;
        }

        EventoVFDTO eventoSiguiente = eventosVFBusiness.findById(evento.getEventoSiguiente());

        if (eventoSiguiente == null) {
            return false;
        }

        return evento.getFecha().before(eventoSiguiente.getFecha());
    }

    @Override
    public boolean trazabilidadFechasFutura(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {

        if (evento == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (evento.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (evento.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        Date fechaActual = new Date();

        return !evento.getFecha().after(fechaActual);
    }

    @Override
    public List<TipoAnomaliaEnum> verificar(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        List<TipoAnomaliaEnum> anomalias = new ArrayList<>();

        if (!integridadHuella(evento)) {
            anomalias.add(TipoAnomaliaEnum.INTEGRIDAD_HUELLA);
        }
        if (!integridadFirma(evento)) {
            anomalias.add(TipoAnomaliaEnum.INTEGRIDAD_FIRMA);
        }
        if (!trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadFechasRegistroAnterior(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadFechasRegistroSiguiente(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadFechasFutura(evento)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_FUTURA);
        }
        return anomalias;
    }

    public void setEventosBiBusiness(IEventosVFBusiness eventosBiBusiness) {
        this.eventosVFBusiness = eventosBiBusiness;
    }
}
