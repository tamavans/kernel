package es.gossan.kernel.app.it.verifactu.business;

import java.io.IOException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map.Entry;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.ResultadoVerificacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner;
import es.gossan.helpers.xml.signature.XadesEpesEnvelopedSigner.KeyStoreType;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.SignaturePolicy;
import es.gossan.it.aeat.verifactu.eventossif.DatosPropiosEventoType;
import es.gossan.it.aeat.verifactu.eventossif.DeteccionAnomaliasRegEventoType;
import es.gossan.it.aeat.verifactu.eventossif.DeteccionAnomaliasRegFacturacionType;
import es.gossan.it.aeat.verifactu.eventossif.EncadenamientoType;
import es.gossan.it.aeat.verifactu.eventossif.EventoType;
import es.gossan.it.aeat.verifactu.eventossif.IDFacturaExpedidaType;
import es.gossan.it.aeat.verifactu.eventossif.IDOtroType;
import es.gossan.it.aeat.verifactu.eventossif.LanzamientoProcesoDeteccionAnomaliasRegEventoType;
import es.gossan.it.aeat.verifactu.eventossif.LanzamientoProcesoDeteccionAnomaliasRegFacturacionType;
import es.gossan.it.aeat.verifactu.eventossif.PersonaFisicaJuridicaESType;
import es.gossan.it.aeat.verifactu.eventossif.RegEventoAntType;
import es.gossan.it.aeat.verifactu.eventossif.RegEventoType;
import es.gossan.it.aeat.verifactu.eventossif.RegistroEvento;
import es.gossan.it.aeat.verifactu.eventossif.SiNoType;
import es.gossan.it.aeat.verifactu.eventossif.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.it.aeat.verifactu.suministrolr.RegistroFacturaType;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VerificacionAnomaliasVFBusiness implements IVerificacionAnomaliasVFBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerificacionAnomaliasVFBusiness.class);

    private static final String ID_VERSION = "1.0"; // Lista L15E de Verifactu, buscar y reemplazar cuando cambie
    private static final String TIPO_HUELLA = "SHA256"; // Lista L12E de Verifactu

    private final IEventosVFBusiness eventosVFBusiness;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IDetectarAnomaliasRegistroBusiness<EventoVFDTO> detectarAnomaliasRegistroEventoBusiness;
    private final IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness;
    private final ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness;
    private final ISettingsVFBusiness settingsVFBusiness;

    public VerificacionAnomaliasVFBusiness(//
            IEventosVFBusiness eventosVFBusiness, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IDetectarAnomaliasRegistroBusiness<EventoVFDTO> detectarAnomaliasRegistroEventoBusiness, //
            IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> detectarAnomaliasRegistroFacturacionBusiness, //
            ISistemaInformaticoBusiness<SistemaInformaticoType> sistemaInformaticoBusiness, //
            ISettingsVFBusiness settingsVFBusiness //
    ) {
        this.eventosVFBusiness = eventosVFBusiness;
        this.empresaBIBusiness = empresaBIBusiness;
        this.detectarAnomaliasRegistroEventoBusiness = detectarAnomaliasRegistroEventoBusiness;
        this.detectarAnomaliasRegistroFacturacionBusiness = detectarAnomaliasRegistroFacturacionBusiness;
        this.sistemaInformaticoBusiness = sistemaInformaticoBusiness;
        this.settingsVFBusiness = settingsVFBusiness;
    }

    @Override
    public EventoVFDTO generarEventoInicial(EventoVFDTO... eventos) throws BusinessException, RuleException, ApiException {
        try {
            logger.info("--- VERIFICACION ANOMALIAS VF: INICIO del proceso de verificación de eventos ---");

            if (eventos == null || eventos.length == 0) {
                logger.info("--- INFO: la lista de eventos está vacía ---");
                return null;
            }

            List<EventoVFDTO> listEventosVF = List.of(eventos);
            String totalProcesados = Integer.toString(listEventosVF.size());
            EmpresaBIDTO empresa = empresaBIBusiness.findById(listEventosVF.get(0).getEmpresa());

            logger.info("Número de eventos a verificar: {}", totalProcesados);

            return crearEventoVerificacion(empresa, null, EventoVFTipoEnum.LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_EVENTOS,
                    setDatosPropiosEventoLanzamientoDeteccionAnomaliasRegEvento(totalProcesados), null, null);
        } catch (BusinessException | RuleException | ApiException | JAXBException | ParserConfigurationException | SAXException | IOException
                | XAdES4jException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public ResultadoVerificacionVFDTO verificar(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        try {
            if (evento == null || evento.getId() == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "--- ERROR: El evento a verificar puede ser nulo");

            if (evento.getEventoSiguiente() == null && !esUltimoEvento(evento)) {
                evento = eventosVFBusiness.findById(evento);
            }

            EmpresaBIDTO empresa = empresaBIBusiness.findById(evento.getEmpresa());
            List<Entry<String, Boolean>> resultadosVerificacion = new ArrayList<>();
            ResultadoVerificacionVFDTO resultadoVerificacionVF = new ResultadoVerificacionVFDTO();
            List<EventoVFDTO> listEventoVerificacion = new ArrayList<>();

            List<TipoAnomaliaEnum> anomaliasDetectadas = detectarAnomaliasRegistroEventoBusiness.verificar(evento);

            for (TipoAnomaliaEnum tipo : TipoAnomaliaEnum.values()) {
                if (esTipoAnomaliaNoVerificable(tipo)) {
                    continue;
                }

                resultadosVerificacion.add(new AbstractMap.SimpleEntry<>(tipo.getDescripcion(), !anomaliasDetectadas.contains(tipo)));

                if (anomaliasDetectadas.contains(tipo)) {
                    EventoVFDTO eventoVerificacion = crearEventoVerificacion(empresa, evento.getProceso(),
                            EventoVFTipoEnum.DETECCION_ANOMALIAS_EVENTOS, setDatosPropiosEventoDeteccionAnomaliasRegEvento(evento, tipo),
                            evento.getId(), null);
                    listEventoVerificacion.add(eventoVerificacion);
                }
            }

            logger.info("--- VERIFICACION ANOMALIAS VF: FIN del proceso de verificación del evento {} ---", //
                    evento.getId());

            resultadoVerificacionVF.setResultadosVerificacion(resultadosVerificacion);
            resultadoVerificacionVF.setListEventoVerificacion(listEventoVerificacion);

            return resultadoVerificacionVF;

        } catch (BusinessException | RuleException | ApiException | JAXBException | ParserConfigurationException | SAXException | IOException
                | XAdES4jException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private boolean esUltimoEvento(EventoVFDTO evento) throws BusinessException, RuleException, ApiException {
        EventoVFDTO ultimoEvento = eventosVFBusiness.getLast(evento);
        return ultimoEvento != null && ultimoEvento.getId().equals(evento.getId());
    }

    private DatosPropiosEventoType setDatosPropiosEventoLanzamientoDeteccionAnomaliasRegEvento(String totalProcesados) {
        DatosPropiosEventoType datosPropiosEventoLanzamiento = new DatosPropiosEventoType();
        datosPropiosEventoLanzamiento.setLanzamientoProcesoDeteccionAnomaliasRegEvento(new LanzamientoProcesoDeteccionAnomaliasRegEventoType());
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setRealizadoProcesoSobreIntegridadFirmasRegEvento(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setRealizadoProcesoSobreIntegridadHuellasRegEvento(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setRealizadoProcesoSobreTrazabilidadCadenaRegEvento(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setRealizadoProcesoSobreTrazabilidadFechasRegEvento(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setNumeroDeRegistrosEventoProcesadosSobreIntegridadFirmas(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setNumeroDeRegistrosEventoProcesadosSobreIntegridadHuellas(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setNumeroDeRegistrosEventoProcesadosSobreTrazabilidadCadena(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegEvento()
                .setNumeroDeRegistrosEventoProcesadosSobreTrazabilidadFechas(totalProcesados);
        return datosPropiosEventoLanzamiento;
    }

    private DatosPropiosEventoType setDatosPropiosEventoDeteccionAnomaliasRegEvento(EventoVFDTO evento, TipoAnomaliaEnum tipo) throws JAXBException {
        DatosPropiosEventoType datosPropiosEventoDeteccion = new DatosPropiosEventoType();
        DeteccionAnomaliasRegEventoType deteccionAnomaliasRegEventoType = new DeteccionAnomaliasRegEventoType();
        deteccionAnomaliasRegEventoType.setTipoAnomalia(tipo.getValue());

        RegistroEvento registroEvento = XMLUtils.convertStringToObject(evento.getXml(), RegistroEvento.class);
        RegEventoType regEventoAnomalo = new RegEventoType();
        regEventoAnomalo.setTipoEvento(registroEvento.getEvento().getTipoEvento());
        regEventoAnomalo.setFechaHoraHusoEvento(registroEvento.getEvento().getFechaHoraHusoGenEvento());
        regEventoAnomalo.setHuellaEvento(registroEvento.getEvento().getHuellaEvento());

        deteccionAnomaliasRegEventoType.setRegEventoAnomalo(regEventoAnomalo);
        datosPropiosEventoDeteccion.setDeteccionAnomaliasRegEvento(deteccionAnomaliasRegEventoType);
        return datosPropiosEventoDeteccion;
    }

    @Override
    public EventoVFDTO generarEventoInicial(RegistroVFDTO... registros) throws BusinessException, RuleException, ApiException {
        try {
            logger.info("--- VERIFICACION ANOMALIAS VF: INICIO del proceso de verificación de registros ---");

            if (registros == null || registros.length == 0) {
                logger.info("--- INFO: la lista de registros está vacía ---");
                return null;
            }

            List<RegistroVFDTO> listRegistrosVF = List.of(registros);
            String totalProcesados = Integer.toString(listRegistrosVF.size());
            EmpresaBIDTO empresa = empresaBIBusiness.findById(listRegistrosVF.get(0).getEmpresa());

            logger.info("Número de registros a verificar: {}", totalProcesados);

            return crearEventoVerificacion(empresa, null, EventoVFTipoEnum.LANZAMIENTO_PROCESO_DETECCION_ANOMALIAS_REGISTROS,
                    setDatosPropiosEventoLanzamientoDeteccionAnomaliasRegFacturacion(totalProcesados), null, null);
        } catch (BusinessException | RuleException | ApiException | JAXBException | ParserConfigurationException | SAXException | IOException
                | XAdES4jException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public ResultadoVerificacionVFDTO verificar(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        try {
            if (registro == null || registro.getId() == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "--- ERROR: El registro a verificar puede ser nulo");

            EmpresaBIDTO empresa = empresaBIBusiness.findById(registro.getEmpresa());
            List<Entry<String, Boolean>> resultadosVerificacion = new ArrayList<>();
            ResultadoVerificacionVFDTO resultadoVerificacionVF = new ResultadoVerificacionVFDTO();
            List<EventoVFDTO> listEventoVerificacion = new ArrayList<>();
            new EventoVFDTO();

            List<TipoAnomaliaEnum> anomaliasDetectadas = detectarAnomaliasRegistroFacturacionBusiness.verificar(registro);

            for (TipoAnomaliaEnum tipo : TipoAnomaliaEnum.values()) {
                if (esTipoAnomaliaNoVerificable(tipo)) {
                    continue;
                }

                resultadosVerificacion.add(new AbstractMap.SimpleEntry<>(tipo.getDescripcion(), !anomaliasDetectadas.contains(tipo)));

                if (anomaliasDetectadas.contains(tipo)) {

                    EventoVFDTO eventoVerificacion = crearEventoVerificacion(empresa, registro.getProceso(),
                            EventoVFTipoEnum.DETECCION_ANOMALIAS_REGISTROS, setDatosPropiosEventoDeteccionAnomaliasRegFacturacion(registro, tipo),
                            null, registro.getId());
                    listEventoVerificacion.add(eventoVerificacion);
                }
            }

            logger.info("--- VERIFICACION ANOMALIAS VF: FIN del proceso de verificación del evento {} ---", //
                    registro.getId());

            resultadoVerificacionVF.setResultadosVerificacion(resultadosVerificacion);
            resultadoVerificacionVF.setListEventoVerificacion(listEventoVerificacion);

            return resultadoVerificacionVF;
        } catch (BusinessException | RuleException | ApiException | JAXBException | ParserConfigurationException | SAXException | IOException
                | XAdES4jException | TransformerException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private DatosPropiosEventoType setDatosPropiosEventoLanzamientoDeteccionAnomaliasRegFacturacion(String totalProcesados) {
        DatosPropiosEventoType datosPropiosEventoLanzamiento = new DatosPropiosEventoType();
        datosPropiosEventoLanzamiento
                .setLanzamientoProcesoDeteccionAnomaliasRegFacturacion(new LanzamientoProcesoDeteccionAnomaliasRegFacturacionType());
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setRealizadoProcesoSobreIntegridadFirmasRegFacturacion(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setRealizadoProcesoSobreIntegridadHuellasRegFacturacion(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setRealizadoProcesoSobreTrazabilidadCadenaRegFacturacion(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setRealizadoProcesoSobreTrazabilidadFechasRegFacturacion(SiNoType.S);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setNumeroDeRegistrosFacturacionProcesadosSobreIntegridadFirmas(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setNumeroDeRegistrosFacturacionProcesadosSobreIntegridadHuellas(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setNumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadCadena(totalProcesados);
        datosPropiosEventoLanzamiento.getLanzamientoProcesoDeteccionAnomaliasRegFacturacion()
                .setNumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadFechas(totalProcesados);
        return datosPropiosEventoLanzamiento;
    }

    private DatosPropiosEventoType setDatosPropiosEventoDeteccionAnomaliasRegFacturacion(RegistroVFDTO registro, TipoAnomaliaEnum tipo)
            throws JAXBException {
        DatosPropiosEventoType datosPropiosEventoDeteccion = new DatosPropiosEventoType();
        DeteccionAnomaliasRegFacturacionType deteccionAnomaliasRegFacturacionType = new DeteccionAnomaliasRegFacturacionType();

        deteccionAnomaliasRegFacturacionType.setTipoAnomalia(tipo.getValue());
        datosPropiosEventoDeteccion.setDeteccionAnomaliasRegFacturacion(deteccionAnomaliasRegFacturacionType);

        RegistroFacturaType registroFactura = XMLUtils.convertStringToObject(registro.getXml(), RegistroFacturaType.class);

        if (registroFactura.getRegistroAlta() != null) {
            IDFacturaExpedidaType regFacturaAnomalo = new IDFacturaExpedidaType();
            regFacturaAnomalo.setIDEmisorFactura(registroFactura.getRegistroAlta().getIDFactura().getIDEmisorFactura());
            regFacturaAnomalo.setNumSerieFactura(registroFactura.getRegistroAlta().getIDFactura().getNumSerieFactura());
            regFacturaAnomalo.setFechaExpedicionFactura(registroFactura.getRegistroAlta().getIDFactura().getFechaExpedicionFactura());
            deteccionAnomaliasRegFacturacionType.setRegistroFacturacionAnomalo(regFacturaAnomalo);
        }

        if (registroFactura.getRegistroAnulacion() != null) {
            IDFacturaExpedidaType regFacturaAnomalo = new IDFacturaExpedidaType();
            regFacturaAnomalo.setIDEmisorFactura(registroFactura.getRegistroAnulacion().getIDFactura().getIDEmisorFacturaAnulada());
            regFacturaAnomalo.setNumSerieFactura(registroFactura.getRegistroAnulacion().getIDFactura().getNumSerieFacturaAnulada());
            regFacturaAnomalo.setFechaExpedicionFactura(registroFactura.getRegistroAnulacion().getIDFactura().getFechaExpedicionFacturaAnulada());
            deteccionAnomaliasRegFacturacionType.setRegistroFacturacionAnomalo(regFacturaAnomalo);
        }

        datosPropiosEventoDeteccion.setDeteccionAnomaliasRegFacturacion(deteccionAnomaliasRegFacturacionType);
        return datosPropiosEventoDeteccion;
    }

    private boolean esTipoAnomaliaNoVerificable(TipoAnomaliaEnum tipo) {
        return tipo == TipoAnomaliaEnum.INTEGRIDAD_OTROS || //
                tipo == TipoAnomaliaEnum.TRAZABILIDAD_CADENA_REGISTRO_OTROS || //
                tipo == TipoAnomaliaEnum.TRAZABILIDAD_CADENA_HUELLA_OTROS || //
                tipo == TipoAnomaliaEnum.TRAZABILIDAD_CADENA_OTROS || //
                tipo == TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_OTROS || //
                tipo == TipoAnomaliaEnum.TRAZABILIDAD_OTROS || //
                tipo == TipoAnomaliaEnum.OTROS; //
    }

    private EventoVFDTO crearEventoVerificacion(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, EventoVFTipoEnum tipoEvento,
            DatosPropiosEventoType datosPropiosEvento, Long codEventoAnomalo, Long codRegistroAnomalo) throws BusinessException, RuleException,
            ApiException, JAXBException, ParserConfigurationException, SAXException, IOException, XAdES4jException, TransformerException {

        EventoVFDTO eventoFilter = new EventoVFDTO();
        eventoFilter.setEmpresa(empresa);
        EventoVFDTO eventoAnterior = eventosVFBusiness.getLast(eventoFilter);

        EventoVFDTO eventoAnomalia = new EventoVFDTO();
        eventoAnomalia.setFecha(new Date());
        eventoAnomalia.setEmpresa(empresa);
        eventoAnomalia.setProceso(proceso);
        eventoAnomalia.setTipo(tipoEvento);

        RegistroEvento registroEvento = new RegistroEvento();
        registroEvento.setIDVersion(ID_VERSION);
        EventoType eventoType = new EventoType();
        registroEvento.setEvento(eventoType);

        eventoType.setSistemaInformatico(sistemaInformaticoBusiness.generar());
        eventoType.getSistemaInformatico().setIDOtro(new IDOtroType());
        eventoType.setFechaHoraHusoGenEvento(DateTimeFormat.format(new Date()));
        eventoType.setTipoEvento(tipoEvento.getValueVerifactu());
        eventoType.setDatosPropiosEvento(datosPropiosEvento);

        eventoType.setObligadoEmision(generarDatosObligadoRemision(empresa));

        eventoType.setEncadenamiento(generarDatosEncadenamiento(eventoAnterior));

        eventoType.setTipoHuella(TIPO_HUELLA);
        eventoType.setHuellaEvento(GeneradorHuella.calcularHuellaEvento(registroEvento));

        eventoAnomalia.setXml(XMLUtils.convertDocumentToString(firmarXML(registroEvento)));

        if (codEventoAnomalo != null) {
            eventoAnomalia.setCodEventoAnomalo(codEventoAnomalo);
        }

        if (codRegistroAnomalo != null) {
            eventoAnomalia.setCodRegistroAnomalo(codRegistroAnomalo);
        }

        if (eventoAnterior != null) {
            eventoAnomalia.setEventoAnterior(eventoAnterior);
        }

        eventosVFBusiness.create(eventoAnomalia);

        if (eventoAnterior != null) {
            eventoAnterior.setEventoSiguiente(eventoAnomalia);
            eventosVFBusiness.modify(eventoAnterior);
        }

        verificarEventoCreado(eventoAnomalia);

        return eventoAnomalia;
    }

    private PersonaFisicaJuridicaESType generarDatosObligadoRemision(EmpresaBIDTO empresa) {
        PersonaFisicaJuridicaESType obligadoiRemision = new PersonaFisicaJuridicaESType();
        obligadoiRemision.setNombreRazon(empresa.getName());
        obligadoiRemision.setNIF(empresa.getCif().replace("ES", ""));
        return obligadoiRemision;
    }

    private EncadenamientoType generarDatosEncadenamiento(EventoVFDTO eventoAnterior) throws JAXBException {
        EncadenamientoType encadenamientoType = new EncadenamientoType();
        RegEventoAntType regEventoAntType = new RegEventoAntType();

        if (eventoAnterior != null) {
            encadenamientoType.setPrimerEvento(SiNoType.N.value());

            RegistroEvento registroEventoAnterior = XMLUtils.convertStringToObject(eventoAnterior.getXml(), RegistroEvento.class);
            regEventoAntType.setTipoEvento(registroEventoAnterior.getEvento().getTipoEvento());
            regEventoAntType.setFechaHoraHusoGenEvento(registroEventoAnterior.getEvento().getFechaHoraHusoGenEvento());
            regEventoAntType.setHuellaEvento(registroEventoAnterior.getEvento().getHuellaEvento());

        } else {
            encadenamientoType.setPrimerEvento(SiNoType.S.value());
        }

        encadenamientoType.setEventoAnterior(regEventoAntType);
        return encadenamientoType;
    }

    private Document firmarXML(RegistroEvento registroEvento) throws JAXBException, ParserConfigurationException, SAXException, IOException,
            BusinessException, XAdES4jException, RuleException, ApiException {

        SettingVFDTO setting = settingsVFBusiness.recuperar();

        XadesEpesEnvelopedSigner xadesEpesEnvelopedSigner = new XadesEpesEnvelopedSigner(KeyStoreType.PKCS12,
                settingsVFBusiness.getCertificadoRuta(setting).toString(), setting.getCertificadoPass(), SignaturePolicy.IDENTIFIER,
                SignaturePolicy.getDocumentStream(), SignaturePolicy.DOCUMENT_LOCATION_URL);

        return xadesEpesEnvelopedSigner.sign(XMLUtils.convertObjecToDocument(registroEvento));
    }

    private void verificarEventoCreado(EventoVFDTO eventoAnomalia) throws BusinessException, RuleException, ApiException {
        List<TipoAnomaliaEnum> anomaliasDetectadas = detectarAnomaliasRegistroEventoBusiness.verificar(eventoAnomalia);
        Integer totalAnomalias = 0;
        for (TipoAnomaliaEnum tipo : TipoAnomaliaEnum.values()) {
            if (esTipoAnomaliaNoVerificable(tipo)) {
                continue;
            }

            if (anomaliasDetectadas.contains(tipo)) {
                totalAnomalias += 1;
            }
        }

        logger.info("Creado evento de verificación tipo {} con {} anomalías.", eventoAnomalia.getTipo().getValue(), totalAnomalias);
    }
}
