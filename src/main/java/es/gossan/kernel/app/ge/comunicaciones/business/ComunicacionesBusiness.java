package es.gossan.kernel.app.ge.comunicaciones.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarAlarmasDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosConsultaDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsConsultaDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.MensajesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.ra.alarmas.business.AlarmasRABusiness;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.sp.data.business.IMensajesSPBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.sms.business.ISMSFacade;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ComunicacionesBusiness implements IComunicacionesBusiness {

    public static class LogItem {
        private String label;
        private String value;

        LogItem(String label, String value) {
            this.label = label;
            this.value = value;
        }

        @Override
        public String toString() {
            return label + ";" + value + ";";
        }

        public String getLabel() {
            return label;
        }

        public String getValue() {
            return value;
        }
    }

    public static class LogItemSend {
        private String destiny;
        private String date;
        private String result;

        LogItemSend(String destiny, String date, String result) {
            this.destiny = destiny;
            this.date = date;
            this.result = result;
        }

        @Override
        public String toString() {
            return destiny + ";" + date + ";" + result;
        }

        public String getDestiny() {
            return destiny;
        }

        public String getDate() {
            return date;
        }

        public String getResult() {
            return result;
        }
    }

    private static final Logger logger = LoggerFactory.getLogger(ComunicacionesBusiness.class);

    private IContextApp contextApp;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IMensajesSPBusiness mensajesSPBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IMailBusiness mailBusiness;
    private ISMSFacade smsFacade;
    private IUtilsMessages utilsMessages;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private static boolean procesoEnvioAlarmasOn = false;

    private static final String LOG_ENVIO = "LOG ENVIO: ";
    private static final String OK = "Ok";
    private static final String ERROR = "Error";

    public void init() {
        // No hacemos nada
    }

    /**
     * @return Devuelve el numero de avisos generados
     */
    @Override
    public long generarComunicacionesDevoluciones() throws BusinessException, RuleException, ApiException {

        long numAvisos = 0;
        ParamGSDTO param = null;
        Long estado = null;
        Long tipo = null;
        Long trabajo = null;
        Long codasignacion = null;
        List<IncidenciasPasosSPDTO> list = null;
        String telefono;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                estado = Long.parseLong(param.getValor().trim());
            } catch (Exception ex) {
                estado = null;
            }
        }
        if (estado != null) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    tipo = Long.parseLong(param.getValor().trim());
                } catch (Exception ex) {
                    tipo = null;
                }
            }
            if (tipo != null) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        trabajo = Long.parseLong(param.getValor().trim());
                    } catch (Exception ex) {
                        trabajo = null;
                    }
                }
                if (trabajo != null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            codasignacion = Long.parseLong(param.getValor().trim());
                        } catch (Exception ex) {
                            codasignacion = null;
                        }
                    }
                }
            }
        }

        if (estado == null || tipo == null || trabajo == null || codasignacion == null) {
            logger.warn("Falta estado, trabajo, tipo o codigo de asignación");
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
        }

        IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
        filtro.setEstado(new EstadosSPDTO(estado));
        filtro.setTipo(new TiposSPDTO(tipo));
        filtro.setTrabajo(new TrabajosSPDTO(trabajo));
        filtro.setCodAsignacion(codasignacion);
        list = incidenciasPasosSPBusiness.obtenerIncidenciasDevolucionesComunicacion(filtro);

        if (list != null && !list.isEmpty()) {
            AlarmasRADTO alarma = null;
            IncidenciasPasosSPDTO incidencia = null;

            for (IncidenciasPasosSPDTO item : list) {

                telefono = telefonoMovil(StringUtils.join(item.getIncidencia().getCliente().getTxtNumtelf1(), UtilsEnum.TOKEN_PTOCOMA,
                        item.getIncidencia().getCliente().getTxtNumtelf2()));

                if (telefono != null) {

                    // Insert into RA_ALARMAS
                    alarma = new AlarmasRADTO();
                    alarma.setCliente(item.getIncidencia().getCliente());
                    alarma.setPeriodo(new PeriodosBIDTO(0l));
                    alarma.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.COMUNICACION_DEVOLUCIONES);
                    alarma.setFecEjecucion(null);
                    alarma.setNumCaducidad(1l);
                    alarma.setImpAlarma(0d);
                    alarma.setTxtDirmail(Constantes.Alarmas.PREFIJO_SMSTO + telefono);
                    alarma.setTxtSubject(parseoIncidenciaTxtSMS(parseoGeneralTxtSMS(obtenerTxtSMS(item.getIncidencia().getCliente())), item));
                    alarma.setFecIntro(new Date());
                    alarma.setBoolCorteSoftsitch(0);
                    alarma.setNumIntentosSnmp(0l);
                    alarma.setCodTipAlarma(0l);
                    alarmasRABusiness.create(alarma);

                    // Avanazar la incidencia para marcarla como procesada (sp_inciencias_pasos y sp_incidencias_asignaciones)
                    // GESTIONDEUDA_TRABAJO_POST
                    incidencia = new IncidenciasPasosSPDTO();
                    incidencia.setIncidencia(item.getIncidencia());
                    incidencia.setCodSeq(item.getCodSeq());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO_POST);
                    incidencia.setTrabajo(new TrabajosSPDTO());
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            incidencia.getTrabajo().setId(Long.parseLong(param.getValor()));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                    incidenciasPasosSPBusiness.anvanzarIncidenciaTrabajo(incidencia);
                    numAvisos++;
                }
            }
        }

        return numAvisos;
    }

    private String obtenerTxtSMSCliente(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO();
        List<ClienteAtributoCCDTO> clienteAtributoList;

        clienteAtributo.setCliente(cliente);
        clienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.Cliente.LOCALE));

        clienteAtributoList = clienteAtributoCCBusiness.find(clienteAtributo);

        if (clienteAtributoList == null || clienteAtributoList.isEmpty()) {
            return null;
        } else {
            return obtenerTxtSMSGsParam(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_SMS + "_" + clienteAtributoList.get(0).getValue());
        }
    }

    private String obtenerTxtSMSGsParam(String txtParam) throws RuleException, BusinessException, ApiException {
        ParamGSDTO param = null;
        String txtSMS = null;

        param = paramGSBusiness.obtenerParametro(txtParam);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            MensajesSPDTO sms = new MensajesSPDTO();
            try {
                smsSetId(param, sms);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
            }
            sms = mensajesSPBusiness.findById(sms);
            txtSMS = sms.getName();
        }

        return txtSMS;
    }

    private void smsSetId(ParamGSDTO param, MensajesSPDTO sms) throws RuleException {
        try {
            sms.setId(Long.parseLong(param.getValor().trim()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
        }
    }

    private String obtenerTxtSMS(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        String txtSMS = null;

        txtSMS = obtenerTxtSMSCliente(cliente);

        if (StringUtils.isBlank(txtSMS)) {
            txtSMS = obtenerTxtSMSGsParam(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_SMS.toString());
        }

        if (StringUtils.isBlank(txtSMS)) {
            logger.warn("Falta el parametros Mensaje SMS");
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
        }

        return txtSMS;
    }

    private String parseoIncidenciaTxtSMS(String txtSMS, IncidenciasPasosSPDTO incidenciaPasos) throws BusinessException, ApiException {
        DecimalFormat fdc = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);

        if (StringUtils.indexOf(txtSMS, "|ACUMDEUDA|") >= 0) {
            CarteraCODTO co = new CarteraCODTO();
            co.setCodCliente(incidenciaPasos.getIncidencia().getCliente().getId());
            txtSMS = StringUtils.replace(txtSMS, "|ACUMDEUDA|", fdc.format(carteraCOBusiness.obtenerImporteClienteCartera(co)));
        }

        if (StringUtils.indexOf(txtSMS, "|DEUDADEV|") >= 0) {
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(incidenciaPasos.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                txtSMS = StringUtils.replace(txtSMS, "|DEUDADEV|", fdc.format(valorDeuda.get(0)));
            } else {
                logger.error("No se ha encontrado el valor de la deuda");
            }
        }

        Pattern pattern = Pattern.compile("\\|DEUDADEV\\+(\\d+|\\d+[\\.\\,]\\d+)\\|");
        Matcher matcher = pattern.matcher(txtSMS);

        if (matcher.find()) {
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(incidenciaPasos.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                txtSMS = matcher.replaceAll(fdc.format(valorDeuda.get(0) + Double.parseDouble(matcher.group(1).replace(",", "."))));
            } else {
                logger.error("No se ha encontrado el valor de la deuda");
            }
        }

        if (StringUtils.indexOf(txtSMS, "|NUMFACTURA|") >= 0 //
                && incidenciaPasos.getIncidencia().getFactura() != null //
                && !StringUtils.isBlank(incidenciaPasos.getIncidencia().getFactura().getNumFactura())) {
            txtSMS = StringUtils.replace(txtSMS, "|NUMFACTURA|", incidenciaPasos.getIncidencia().getFactura().getNumFactura());
        }

        if (StringUtils.indexOf(txtSMS, "|CODCLIENTE|") >= 0) {
            txtSMS = StringUtils.replace(txtSMS, "|CODCLIENTE|", incidenciaPasos.getIncidencia().getCliente().getId().toString());
        }

        return txtSMS;
    }

    private String parseoGeneralTxtSMS(String txtSMS) {
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
        GregorianCalendar gc = null;
        if (StringUtils.indexOf(txtSMS, "|FECHA|") >= 0) {
            gc = new GregorianCalendar();
            txtSMS = StringUtils.replace(txtSMS, "|FECHA|", sdf.format(gc.getTime()));
        }

        if (StringUtils.indexOf(txtSMS, "|FECHA+1|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 1);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+1|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+2|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 2);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+2|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+3|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 3);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+3|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+4|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 4);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+4|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+5|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 5);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+5|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+6|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 6);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+6|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+7|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(Calendar.DAY_OF_YEAR, 7);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+7|", sdf.format(gc.getTime()));
        }

        return txtSMS;
    }

    /**
     * @return Devuelve el numero de incidencias avanzadas
     */
    @Override
    public long avanzarIncidenciasEnBloque(ComunicacionesDTO dto) throws BusinessException {
        long contador = 0;// contador de incidencias procesadas
        List<IncidenciasPasosSPDTO> incidencias = null;
        if (dto != null && dto.getCodTrabajoActual() != null && dto.getCodTrabajoSiguiente() != null && dto.getNumdias() != null
                && dto.getNumdias().longValue() > 0) {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            filtro.setTrabajo(new TrabajosSPDTO(dto.getCodTrabajoActual()));
            filtro.setNumdias(dto.getNumdias());
            incidencias = incidenciasPasosSPBusiness.obtenerIncidenciasPorTrabajo(filtro);
            ClienteBloqueoCCDTO clibl = null;
            if (incidencias != null && !incidencias.isEmpty()) {
                for (IncidenciasPasosSPDTO item : incidencias) {
                    item.setTrabajo(new TrabajosSPDTO(dto.getCodTrabajoSiguiente()));
                    // crea los registros en sp_incidencias_pasos y sp-incidenicas-asignaciones.
                    incidenciasPasosSPBusiness.anvanzarIncidenciaTrabajo(item);
                    contador++;

                    if (Boolean.TRUE.equals(dto.getBloquear())) {
                        clibl = new ClienteBloqueoCCDTO();
                        clibl.setCodIncidencia(item.getIncidencia().getId());
                        if (contextApp.getUser() != null) {
                            clibl.setUsuario(contextApp.getUser().getUsername());
                        } else {
                            clibl.setUsuario("No informado");
                        }
                        clibl.setFecAlta(new Date());
                        clienteBloqueoCCBusiness.bloquearPorIncidencia(clibl);
                    }
                }
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error en los datos internos");
        }
        return contador;
    }

    @Override
    public void enviarCorreosConsulta(EnviarCorreosConsultaDTO dto) {
        if (dto.getDatos() == null || dto.getDatos().isEmpty())
            return;

        Map<String, String> param = new HashMap<>();

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        long delay = delayMail();

        FileDTO template = findTemplateMailEnvioBuscador();

        MailDTO mdto;
        boolean error;

        for (Map<String, String> item : dto.getDatos()) {

            String mailCliente = item.get("MAIL");
            String idCliente = item.get("CLIENTE");

            if (!StringUtils.isBlank(mailCliente)) {
                try {
                    UtilsEnum.instance.sleep(delay);

                    String bodyParsed = dto.getCuerpo();

                    for (Entry<String, String> entry : item.entrySet()) {
                        bodyParsed = StringUtils.replace(bodyParsed, "{" + entry.getKey().trim() + "}", entry.getValue());
                    }

                    param.put("body", bodyParsed);

                    mdto = new MailDTO();
                    mdto.setTemplate(template);
                    mdto.setSubject(dto.getAsunto());
                    mdto.setMails(mailsCliente(mailCliente));
                    mdto.setParamsTemplate(param);
                    mdto.setAttachements(new ArrayList<>());

                    if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                        for (FileDTO file : dto.getAdjuntos()) {
                            mdto.getAttachements().add(file);
                        }
                    }

                    if (StringUtils.isNumeric(idCliente)) {
                        mailBusiness.configFromCliente(Long.parseLong(idCliente));
                    } else {
                        mailBusiness.configFromGsParam();
                    }

                    mailBusiness.sendMail(mdto);

                    error = false;
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    error = true;
                }

                listLogItemSend.add(new LogItemSend(mailCliente, sdf.format(new Date()), (error ? ERROR : OK)));
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_CONSULTA_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_CONSULTA_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getCuerpo(), //
                dto.getAdjuntos(), //
                template, //
                listLogItemSend);
    }

    @Override
    public void enviarAlarmas(EnviarAlarmasDTO dto) {
        synchronized (AlarmasRABusiness.class) {
            try {
                procesoEnvioAlarmasOn = true;

                List<AlarmasRADTO> list = null;
                StringBuilder smsError = new StringBuilder();
                boolean error = false;
                String empresa = obtenerEmpresa();
                long contador = 0; // cuenta el numero de alarmas enviadas con exito

                AlarmasRADTO filtro = new AlarmasRADTO();
                if (dto.getAlarmas() != null && !dto.getAlarmas().isEmpty()) {
                    filtro.setAlarmasSeleccionadas(dto.getAlarmas());
                }
                list = alarmasRABusiness.obtenerAlamarmas4ProcesoEnvio(filtro);

                if (list != null && !list.isEmpty()) {
                    smsError.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_ERROR_SMS_ALARMAS));
                    boolean fail = false;
                    MailDTO mdto = null;
                    for (AlarmasRADTO alarma : list) {
                        try {
                            fail = false;
                            if (alarma.getBoolEjecutadoEnum() == null || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.SIN_PROCESAR
                                    || alarma.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.COMUNICACION_DEVOLUCIONES) {

                                if (!StringUtils.isBlank(alarma.getTxtDirmail())) {
                                    if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_MAILTO)) {
                                        String[] mails = UtilsEnum.instance.tokenizer(StringUtils.substring(alarma.getTxtDirmail(), 7));
                                        if (mails != null && mails.length > 0) {
                                            Map<String, String> paramsTemplate = new HashMap<>();
                                            paramsTemplate.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_EMPRESA, empresa);
                                            paramsTemplate.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_SUBJECT_MAIL,
                                                    StringUtils.isBlank(alarma.getTxtSubject()) ? StringUtils.EMPTY : alarma.getTxtSubject());
                                            paramsTemplate.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_BODY_MAIL,
                                                    StringUtils.isBlank(alarma.getTxtTexto()) ? StringUtils.EMPTY : alarma.getTxtTexto());

                                            mdto = new MailDTO();

                                            mdto.setSubject(alarma.getTxtSubject());
                                            mdto.setMails(Arrays.asList(mails));

                                            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_ALARMA);
                                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                                mdto.setTemplate(new FileDTO(param.getValor()));
                                            } else {
                                                mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.Alarmas.FILE));
                                            }

                                            mdto.setParamsTemplate(paramsTemplate);

                                            if (alarma.getCliente() != null && alarma.getCliente().getId() != null) {
                                                mailBusiness.configFromCliente(alarma.getCliente().getId());
                                            } else {
                                                mailBusiness.configFromGsParam();
                                            }

                                            mailBusiness.sendMailAsync(mdto);
                                            contador++;
                                        }
                                    } else {
                                        if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_SMSTO)) {
                                            String[] sms = UtilsEnum.instance.tokenizer(StringUtils.substring(alarma.getTxtDirmail(), 6));
                                            if (sms != null && sms.length > 0) {
                                                SMSDTO ele = new SMSDTO();
                                                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COM_SMS_CERTIFICADO);
                                                ele.setCertificado(
                                                        param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor()));
                                                for (String item : sms) {
                                                    ele.setDestinatario(item);
                                                    ele.setMensaje(alarma.getTxtSubject());
                                                    smsFacade.enviarSMS(ele);
                                                    contador++;
                                                }
                                            }
                                        } else {
                                            error = true;
                                            smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                                            fail = true;
                                        }
                                    }

                                } else {
                                    error = true;
                                    smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                                    fail = true;
                                }

                                if (!fail) {
                                    alarmasRABusiness.updateProcesoEnvioAlarmaCliente(alarma);
                                }

                            }
                        } catch (BusinessException | RuleException | BusinessMailException e) {
                            error = true;
                            smsError.append(" ").append(String.valueOf(alarma.getId())).append(", ");
                            logger.error(e.getMessage(), e);
                        }
                    }
                }

                String avisos = "";
                if (error) {
                    int max = smsError.lastIndexOf(", ");
                    if (max > 0) {
                        avisos = smsError.substring(0, max);
                    } else {
                        avisos = smsError.toString();
                    }
                }

                avisos = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIOS_INFO_SMS_ALARMAS, String.valueOf(contador))
                        + " <br />" + avisos;

                mailNotificacion(dto.getMailNotificacion(),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_ASUNTO),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_NOMBER_PROCESO), avisos);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                procesoEnvioAlarmasOn = false;
            }
        }
    }

    private String obtenerEmpresa() {
        String empresa = "";
        try {
            ParamGSDTO parametro = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
            if (parametro != null && !StringUtils.isBlank(parametro.getValor())) {
                empresa = parametro.getValor();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        return empresa;
    }

    @Override
    public boolean isActiveProcEnvioAlarmas() {
        return procesoEnvioAlarmasOn;
    }

    @Override
    public void enviarSmsConsulta(EnviarSmsConsultaDTO dto) {
        if (dto.getDatos() == null || dto.getDatos().isEmpty())
            return;

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        boolean error;

        long delay = delaySMS();

        for (Map<String, String> item : dto.getDatos()) {

            String telefRegistro = enviarSmsConsultaGetTelefono(item);

            if (!StringUtils.isBlank(telefRegistro)) {

                UtilsEnum.instance.sleep(delay);

                String telefono = telefonoMovil(telefRegistro);

                List<String> telefonos = new ArrayList<>();

                if (telefono != null)
                    telefonos.add(telefono);

                if (!telefonos.isEmpty()) {
                    try {
                        String bodyParsed = dto.getTexto();
                        for (Entry<String, String> entry : item.entrySet()) {
                            bodyParsed = StringUtils.replace(bodyParsed, "{" + entry.getKey().trim() + "}", entry.getValue());
                        }

                        SMSDTO sms = new SMSDTO();
                        sms.setMensaje(bodyParsed);

                        for (String ntelf : telefonos) {
                            sms.setDestinatario(ntelf);
                            smsFacade.enviarSMS(sms);
                        }

                        error = false;
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                        error = true;
                    }

                    listLogItemSend
                            .add(new LogItemSend(String.join(UtilsEnum.TOKEN_PTOCOMA, telefonos), sdf.format(new Date()), (error ? ERROR : OK)));
                }
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_CONSULTA_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_CONSULTA_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getTexto(), //
                null, //
                null, //
                listLogItemSend);
    }

    private String enviarSmsConsultaGetTelefono(Map<String, String> item) {
        if (item.containsKey("TELEFONO"))
            return item.get("TELEFONO");

        if (item.containsKey("TELÉFONO"))
            return item.get("TELÉFONO");

        if (item.containsKey("TELÉFONO MÓVIL"))
            return item.get("TELÉFONO MÓVIL");

        if (item.containsKey("TELEFONO MOVIL"))
            return item.get("TELEFONO MOVIL");

        if (item.containsKey("TELEFONO MÓVIL"))
            return item.get("TELEFONO MÓVIL");

        if (item.containsKey("TELÉFONO MOVIL"))
            return item.get("TELÉFONO MOVIL");

        return StringUtils.EMPTY;
    }

    @Override
    public void enviarSmsBuscador(EnviarSmsBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        enviarSmsBuscadorCliente(dto);

        enviarSmsBuscadorAbonado(dto);
    }

    public void enviarSmsBuscadorCliente(EnviarSmsBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFiltroCliente() == null)
            return;

        if (StringUtils.isBlank(dto.getTexto()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "texto");

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        boolean error;

        long delay = delaySMS();

        dto.getFiltroCliente().setLimiteResultados(null);

        List<ClienteCCDTO> clientes = clienteCCBusiness.threadFind(dto.getFiltroCliente());

        if (clientes != null && !clientes.isEmpty()) {

            for (ClienteCCDTO item : clientes) {

                UtilsEnum.instance.sleep(delay);

                String telefono = telefonoMovil(StringUtils.join(item.getTxtNumtelf1(), UtilsEnum.TOKEN_PTOCOMA, item.getTxtNumtelf2()));

                List<String> telefonos = new ArrayList<>();

                if (telefono != null)
                    telefonos.add(telefono);

                telefonos.addAll(telefonosAbonados(item));

                if (!telefonos.isEmpty()) {
                    try {
                        SMSDTO sms = new SMSDTO();
                        sms.setCliente(item.getName());
                        sms.setMensaje(dto.getTexto());

                        for (String ntelf : telefonos) {
                            sms.setDestinatario(ntelf);
                            smsFacade.enviarSMS(sms);
                        }

                        error = false;
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                        error = true;
                    }

                    listLogItemSend
                            .add(new LogItemSend(String.join(UtilsEnum.TOKEN_PTOCOMA, telefonos), sdf.format(new Date()), (error ? ERROR : OK)));
                }
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getTexto(), //
                null, //
                null, //
                listLogItemSend);
    }

    public void enviarSmsBuscadorAbonado(EnviarSmsBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFiltroAbonado() == null)
            return;

        if (StringUtils.isBlank(dto.getTexto()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "texto");

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        boolean error;

        long delay = delaySMS();

        dto.getFiltroAbonado().setLimiteQuery(null);

        List<AbonadosCCDTO> abonados = abonadosCCBusiness.threadFindGranular(dto.getFiltroAbonado());

        Map<Long, Boolean> notificados = new HashMap<>();

        if (abonados != null && !abonados.isEmpty()) {

            for (AbonadosCCDTO item : abonados) {

                if (item.getCliente() != null //
                        && item.getCliente().getId() != null //
                        && (!StringUtils.isBlank(item.getCliente().getTxtNumtelf1()) //
                                || !StringUtils.isBlank(item.getCliente().getTxtNumtelf2())) //
                        && !notificados.containsKey(item.getCliente().getId())) {

                    notificados.put(item.getCliente().getId(), Boolean.TRUE);

                    UtilsEnum.instance.sleep(delay);

                    String telefono = telefonoMovil(
                            StringUtils.join(item.getCliente().getTxtNumtelf1(), UtilsEnum.TOKEN_PTOCOMA, item.getCliente().getTxtNumtelf2()));

                    List<String> telefonos = new ArrayList<>();

                    if (telefono != null)
                        telefonos.add(telefono);

                    if (!telefonos.isEmpty()) {
                        try {
                            SMSDTO sms = new SMSDTO();
                            sms.setCliente(item.getCliente().getName());
                            sms.setMensaje(dto.getTexto());

                            for (String ntlef : telefonos) {
                                sms.setDestinatario(ntlef);
                                smsFacade.enviarSMS(sms);
                            }

                            error = false;
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            error = true;
                        }

                        listLogItemSend
                                .add(new LogItemSend(String.join(UtilsEnum.TOKEN_PTOCOMA, telefonos), sdf.format(new Date()), (error ? ERROR : OK)));
                    }
                }
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getTexto(), //
                null, //
                null, //
                listLogItemSend);
    }

    @Override
    public void enviarCorreosBuscador(EnviarCorreosBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        enviarCorreosBuscadorCliente(dto);

        enviarCorreosBuscadorAbonado(dto);
    }

    private void enviarCorreosBuscadorCliente(EnviarCorreosBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFiltroCliente() == null)
            return;

        if (StringUtils.isBlank(dto.getAsunto()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "asunto");

        if (StringUtils.isBlank(dto.getCuerpo()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "cuerpo");

        if (dto.getPlantilla() != null && StringUtils.isBlank(dto.getPlantilla().getName()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "plantilla.name");

        Map<String, String> param = new HashMap<>();
        param.put("body", dto.getCuerpo());

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        long delay = delayMail();

        FileDTO template = dto.getPlantilla() != null ? dto.getPlantilla() : findTemplateMailEnvioBuscador();

        dto.getFiltroCliente().setLimiteResultados(null);

        List<ClienteCCDTO> clientes = clienteCCBusiness.threadFind(dto.getFiltroCliente());

        if (clientes != null && !clientes.isEmpty()) {

            MailDTO mdto;
            boolean error;

            for (ClienteCCDTO item : clientes) {

                if (!StringUtils.isBlank(item.getTxtEmail())) {
                    try {
                        UtilsEnum.instance.sleep(delay);

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(dto.getAsunto());
                        mdto.setMails(mailsCliente(item.getTxtEmail()));
                        mdto.setParamsTemplate(param);
                        mdto.setAttachements(new ArrayList<>());

                        if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                            for (FileDTO file : dto.getAdjuntos()) {
                                mdto.getAttachements().add(file);
                            }
                        }

                        mailBusiness.configFromCliente(item.getId());
                        mailBusiness.sendMail(mdto);

                        error = false;
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                        error = true;
                    }

                    listLogItemSend.add(new LogItemSend(item.getTxtEmail(), sdf.format(new Date()), (error ? ERROR : OK)));
                }
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getCuerpo(), //
                dto.getAdjuntos(), //
                template, //
                listLogItemSend);
    }

    private void enviarCorreosBuscadorAbonado(EnviarCorreosBuscadorDTO dto) throws BusinessException, ApiException, RuleException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFiltroAbonado() == null)
            return;

        if (StringUtils.isBlank(dto.getAsunto()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "asunto");

        if (StringUtils.isBlank(dto.getCuerpo()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "cuerpo");

        if (dto.getPlantilla() != null && StringUtils.isBlank(dto.getPlantilla().getName()))
            throw new ApiException(ClassIdEnum.CLASS_COMUNICACIONES_BUSINESS, GenericErrorEnum.ERROR_0002, "plantilla.name");

        Map<String, String> param = new HashMap<>();
        param.put("body", dto.getCuerpo());

        List<LogItemSend> listLogItemSend = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        long delay = delayMail();

        FileDTO template = dto.getPlantilla() != null ? dto.getPlantilla() : findTemplateMailEnvioBuscador();

        dto.getFiltroAbonado().setLimiteQuery(null);

        List<AbonadosCCDTO> abonados = abonadosCCBusiness.threadFindGranular(dto.getFiltroAbonado());

        Map<Long, Boolean> notificados = new HashMap<>();

        if (abonados != null && !abonados.isEmpty()) {

            MailDTO mdto = null;
            boolean error;

            for (AbonadosCCDTO item : abonados) {

                if (item.getCliente() != null //
                        && item.getCliente().getId() != null //
                        && !StringUtils.isBlank(item.getCliente().getTxtEmail()) //
                        && !notificados.containsKey(item.getCliente().getId())) {

                    try {
                        notificados.put(item.getCliente().getId(), Boolean.TRUE);

                        UtilsEnum.instance.sleep(delay);

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(dto.getAsunto());
                        mdto.setMails(mailsCliente(item.getCliente().getTxtEmail()));
                        mdto.setParamsTemplate(param);
                        mdto.setAttachements(new ArrayList<>());

                        if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                            for (FileDTO file : dto.getAdjuntos()) {
                                mdto.getAttachements().add(file);
                            }
                        }

                        mailBusiness.configFromCliente(item.getCliente().getId());
                        mailBusiness.sendMail(mdto);

                        error = false;
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                        error = true;
                    }

                    listLogItemSend.add(new LogItemSend(item.getCliente().getTxtEmail(), sdf.format(new Date()), (error ? ERROR : OK)));
                }
            }
        }

        if (!listLogItemSend.isEmpty())
            logger.info(LOG_ENVIO + "{}", listLogItemSend);

        mailNotificacion(dto.getMailNotificacion(), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_ASUNTO), //
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_NOMBRE_PROCESO), //
                dto.getTextoNotificacion(), //
                dto.getCuerpo(), //
                dto.getAdjuntos(), //
                template, //
                listLogItemSend);
    }

    private void mailNotificacion(String mailNotificacion, String asunto, String nombreProceso, String detalleProceso) {
        if (!StringUtils.isBlank(mailNotificacion)) {
            Map<String, String> valores = new HashMap<>();
            valores.put("nombre_proceso", nombreProceso);
            valores.put("detalle_proceso", detalleProceso);

            MailDTO mail = new MailDTO();

            mail.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_RESOURCES_NOTIFICACION_PROCESO_FINALIZADO));
            mail.setSubject(asunto);
            mail.setMails(Arrays.asList(mailNotificacion));
            mail.setParamsTemplate(valores);

            try {
                mailBusiness.configFromSystem();
                mailBusiness.sendMail(mail);
            } catch (ApiMailException | BusinessMailException | BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private void mailNotificacion(String mailNotificacion, //
            String asunto, //
            String nombreProceso, //
            String detalleProceso, //
            String mensajeEnviado, //
            List<FileDTO> adjuntosEnviados, //
            FileDTO plantillaEnviada, //
            List<LogItemSend> listLogItemSend) {

        if (!StringUtils.isBlank(mailNotificacion)) {
            List<LogItem> listLogItem = new ArrayList<>();
            listLogItem.add(new LogItem("Proceso", nombreProceso));

            if (StringUtils.isNotBlank(detalleProceso))
                listLogItem.add(new LogItem("Detalle", detalleProceso));

            Map<String, Object> valores = new HashMap<>();
            valores.put("listLogItem", listLogItem);
            valores.put("messageBody", mensajeEnviado);
            valores.put("listLogItemSend", listLogItemSend);

            MailDTO mail = new MailDTO();

            mail.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_RESOURCES_ENVIO_MAIL_BUSCADOR_NOTIFICACION));
            mail.setSubject(asunto);
            mail.setMails(Arrays.asList(mailNotificacion));
            mail.setParamsTemplate(valores);
            mail.setAttachements(new ArrayList<>());

            if (adjuntosEnviados != null && !adjuntosEnviados.isEmpty()) {
                for (FileDTO file : adjuntosEnviados) {
                    mail.getAttachements().add(file);
                }
            }

            if (plantillaEnviada != null && plantillaEnviada.getData() != null && plantillaEnviada.getData().length > 0) {
                mail.getAttachements().add(plantillaEnviada);
            }

            try {
                mailBusiness.configFromSystem();
                mailBusiness.sendMail(mail);
            } catch (ApiMailException | BusinessMailException | BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    /**
     * @param telefonos
     *            Cadena de texto con números de telefono separados por , o ;
     * @return Primer número de teléfono móvil encontrado en el parámetro.
     */
    @Nullable
    private String telefonoMovil(String telefonos) {
        String telefonoMovil = null;

        if (!StringUtils.isBlank(telefonos)) {

            String[] arrayTelefonos = UtilsEnum.instance.tokenizer(telefonos);

            for (String telefono : arrayTelefonos) {
                telefono = StringUtils.trim(telefono);

                if (UtilsEnum.instance.esTelefonoMovil(telefono)) {
                    telefonoMovil = telefono;
                    break;
                }
            }
        }

        return telefonoMovil;
    }

    /**
     * @return Lista de teléfonos asociados a abonados.
     */
    private List<String> telefonosAbonados(ClienteCCDTO cliente) throws BusinessException {
        List<String> list = new ArrayList<>();

        if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.SMS_BUSCADOR_ADD_ABONADO))) {
            List<String> abonadosTelefonos = abonadosCCBusiness.obtenerAbonadosTelefonos(AbonadosCCDTO.builder().cliente(cliente).build());
            if (abonadosTelefonos != null) {
                for (String t : abonadosTelefonos)
                    list.add(t);
            }
        }

        return list;
    }

    private long delayMail() {
        long delay = 0;

        try {
            String valor = paramGSBusiness.obtenerValor(FinalParamGSEnum.DELAY_MAIL);
            if (!StringUtils.isBlank(valor))
                delay = UtilsEnum.instance.parseLongDefault(valor, 0l);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return delay;
    }

    private long delaySMS() {
        long delay = 0;

        try {
            String valor = paramGSBusiness.obtenerValor(FinalParamGSEnum.DELAY_SMS);
            if (!StringUtils.isBlank(valor))
                delay = UtilsEnum.instance.parseLongDefault(valor, 0l);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return delay;
    }

    private FileDTO findTemplateMailEnvioBuscador() {
        String template = Constantes.Mail.Templates.TEMPLATE_RESOURCES_ENVIO_MAIL_BUSCADOR;

        try {
            String valor = paramGSBusiness.obtenerValor(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
            if (!StringUtils.isBlank(valor))
                template = valor;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return new FileDTO(template);
    }

    /**
     * @param txtEmail
     *            Cadena de texto con las direcciones de correo electrónico separadas por , o ;
     * @return Lista con los correos presentes en <code>txtEmail</code>.
     */
    private List<String> mailsCliente(String txtEmail) {
        List<String> list = new ArrayList<>();

        String[] listMail = UtilsEnum.instance.tokenizer(txtEmail);
        if (listMail != null && listMail.length > 0) {
            for (String sm : listMail) {
                if (EmailValidator.instance.validarMail(sm)) {
                    list.add(sm);
                }
            }
        }

        return list;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setMensajesSPBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        this.mensajesSPBusiness = mensajesSPBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setSmsFacade(ISMSFacade smsFacade) {
        this.smsFacade = smsFacade;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public static void setProcesoEnvioAlarmasOn(boolean procesoEnvioAlarmasOn) {
        ComunicacionesBusiness.procesoEnvioAlarmasOn = procesoEnvioAlarmasOn;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

}
