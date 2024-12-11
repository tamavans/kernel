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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.ge.comunicaciones.AdjuntoDTO;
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
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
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
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.communication.sms.business.ISMSFacade;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ComunicacionesBusiness implements IComunicacionesBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ComunicacionesBusiness.class);

    @Autowired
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

    private static boolean procesoEnvioAlarmasOn = false;

    private static final String LOG_ENVIO = "LOG ENVIO: ";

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

                telefono = obtenerNumeroTelefono(item.getIncidencia().getCliente());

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
        DecimalFormat fdc = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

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
        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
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

    private String obtenerNumeroTelefono(ClienteCCDTO cliente) {
        String telefono = null;

        if (cliente.getTxtNumtelf1() != null) {
            telefono = cliente.getTxtNumtelf1().trim();
            telefono = StringUtils.replace(telefono, " ", "");
            telefono = StringUtils.replace(telefono, "-", "");

            if (telefono.length() > 9) {
                telefono = telefono.substring(0, 9);
            }

            try {
                Long.parseLong(telefono);

                if (!telefono.startsWith("6") && !telefono.startsWith("71") && !telefono.startsWith("72") && !telefono.startsWith("73")
                        && !telefono.startsWith("74")) {
                    telefono = null;
                }
            } catch (Exception ex) {
                telefono = null;
                logger.error("El cliente {} tiene como número de teléfono 1 una cadena no válida.", cliente.getId());
            }
        }

        if (telefono == null) {
            telefono = cliente.getTxtNumtelf2().trim();
            telefono = StringUtils.replace(telefono, " ", "");
            telefono = StringUtils.replace(telefono, "-", "");

            if (telefono.length() > 9) {
                telefono = telefono.substring(0, 9);
            }

            try {
                Long.parseLong(telefono);

                if (!telefono.startsWith("6") && !telefono.startsWith("71") && !telefono.startsWith("72") && !telefono.startsWith("73")
                        && !telefono.startsWith("74")) {
                    telefono = null;
                }
            } catch (Exception ex) {
                telefono = null;
                logger.error("El cliente {} tiene como número de teléfono 2 una cadena no válida.", cliente.getId());
            }
        }

        return telefono;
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

    /**
     * <p>
     * El parametro que controla el funcionamiento de las notificaciones es RED_SYS_NOTIFICACION_PAGO_RECIBIDO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR.
     * </p>
     * 
     * <p>
     * Funcionamiento:
     * </p>
     * 
     * <lu>
     * 
     * <li>Si no existe se notificará todos los pagos.</li>
     * 
     * <li>Si existe y el pago no tiene asociada una incidencia no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia y está cerrada no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y no está en los trabajos indicados en el parámetro se cierra la
     * incidencia y no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y está en los trabajos indicados en el parámetro se notifica el
     * pago.</li>
     * 
     * </lu>
     */
    @Override
    public void notificarPago(CarteraCODTO cartera) {
        try {
            if (cartera == null)
                return;

            if (cartera.getFactura() == null || cartera.getFactura().getId() == null)
                return;

            ParamGSDTO param = null;
            String asunto = null;
            String mails = null;
            String urlClienteGossan = null;
            String codigoTrabajosIncidenciaNotificar = null;
            MailDTO mail = new MailDTO();
            Map<String, String> params = new HashMap<>();
            boolean notificar = true;

            // Si no existe el parámetro con los mail de destino consideramos que no se quiere utilizar la funcionalidad
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_MAILS);
            if (param == null || StringUtils.isEmpty(param.getValor())) {
                return;
            } else {
                mails = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                asunto = param.getValor();
            } else {
                logger.info("Falta el parámetro {}", FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                urlClienteGossan = param.getValor();
            } else {
                logger.info("Falta el parámetro {}", FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaNotificar = param.getValor();
            }

            // Verifico los diferentes estado en los que se tiene que parar el proceso de notificación
            if (codigoTrabajosIncidenciaNotificar != null) {
                notificar = false;

                IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
                introCartera.setFactura(cartera.getFactura());
                List<IntroCarteraCODTO> listIntroCartera = introCarteraCOBusiness.obtenerCodIncidencias(introCartera);

                if (listIntroCartera != null && !listIntroCartera.isEmpty()) {

                    for (IntroCarteraCODTO iIntroCartera : listIntroCartera) {

                        IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness
                                .findById(new IncidenciasPasosSPDTO(iIntroCartera.getCodIncidencia()));

                        if (Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaNotificar))
                                .contains(incidenciasPasos.getTrabajo().getId().toString())) {
                            notificar = true;
                        }
                    }
                }
            }

            if (notificar) {
                mail.setSubject(asunto);
                mail.setTemplate(MailBusiness.TEMPLATE_DISK_CLIENT_NOTIFICACION_PAGO);
                mail.setMails(new ArrayList<>());

                for (String m : UtilsEnum.instance.tokenizer(mails)) {
                    if (EmailValidator.instance.validarMail(m)) {
                        mail.getMails().add(m);
                    }
                }

                if (!mail.getMails().isEmpty()) {
                    ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

                    params.put("codCliente", cliente.getId().toString());
                    params.put("cliente", cliente.getName());
                    params.put("numFactura", cartera.getFactura().getNumFactura());
                    params.put("impFactura", cartera.getImpSaldo().toString());
                    params.put("email", StringUtils.isBlank(cliente.getTxtEmail()) ? "" : cliente.getTxtEmail());
                    params.put("telefono1", StringUtils.isBlank(cliente.getTxtNumtelf1()) ? "" : cliente.getTxtNumtelf1());
                    params.put("telefono2", StringUtils.isBlank(cliente.getTxtNumtelf2()) ? "" : cliente.getTxtNumtelf2());
                    params.put("urlCliente", new StringBuilder(urlClienteGossan).append(cliente.getId()).toString());

                    mail.setParamsTemplate(params);

                    mailBusiness.config();
                    mailBusiness.sendMail(mail);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private Long setDelay(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception ex) {
            return null;
        }
    }

    @Override
    public void enviarCorreosConsulta(EnviarCorreosConsultaDTO dto) {
        Long delay = null;
        Map<String, String> param = new HashMap<>();
        StringBuilder sbuild = new StringBuilder();

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (paramgs != null && !StringUtils.isBlank(paramgs.getValor())) {
                delay = setDelay(paramgs.getValor());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        if (dto.getDatos() != null && !dto.getDatos().isEmpty()) {
            MailDTO mdto = null;
            String template = MailBusiness.TEMPLATE_DISK_ENVIO_MAIL_BUSCADOR;

            try {
                ParamGSDTO pdto;
                pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
                if (pdto != null && !StringUtils.isBlank(pdto.getValor())) {
                    template = pdto.getValor();
                }
            } catch (BusinessException bex) {
                logger.error(bex.getMessage(), bex);
            }

            for (Map<String, String> item : dto.getDatos()) {
                try {
                    String mailCliente = item.get("MAIL");
                    if (!StringUtils.isBlank(mailCliente)) {
                        if (delay != null) {
                            UtilsEnum.instance.sleep(delay);
                        }

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(dto.getAsunto());

                        String[] listMail = StringUtils.split(StringUtils.replace(mailCliente, ",", ";"), ";");
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            for (String sm : listMail) {
                                if (EmailValidator.instance.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

                        String bodyParsed = dto.getCuerpo();
                        for (Entry<String, String> entry : item.entrySet()) {
                            bodyParsed = StringUtils.replace(bodyParsed, "{" + entry.getKey().trim() + "}", entry.getValue());
                        }
                        param.put("body", bodyParsed);

                        mdto.setParamsTemplate(param);

                        if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                            List<AttachementDTO> atdto = new ArrayList<>();

                            for (AdjuntoDTO e : dto.getAdjuntos()) {
                                atdto.add(new AttachementDTO(e.getName(), e.getData()));
                            }

                            mdto.setAttachements(atdto);
                        }

                        mailBusiness.config();
                        mailBusiness.sendMail(mdto);

                        sbuild.append(String.valueOf(mailCliente)).append(", ");
                    }
                } catch (MailGosException | BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        if (sbuild != null)
            logger.info(LOG_ENVIO + "{}", sbuild);

        mailNotificacion(dto.getMailNotificacion(),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_CONSULTA_ASUNTO),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_CONSULTA_NOMBRE_PROCESO),
                (StringUtils.isBlank(dto.getTextoNotificacion()) ? "" : dto.getTextoNotificacion() + " ")
                        + (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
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
                                        String[] mails = StringUtils
                                                .split(StringUtils.replace(StringUtils.substring(alarma.getTxtDirmail(), 7), ",", ";"), ";");
                                        if (mails != null && mails.length > 0) {
                                            Map<String, String> paramsTemplate = new HashMap<>();
                                            paramsTemplate.put(Constantes.Mail.Body.Alarmas.EMPRESA, empresa);
                                            paramsTemplate.put(Constantes.Mail.Body.Alarmas.SUBJECT_MAIL,
                                                    StringUtils.isBlank(alarma.getTxtSubject()) ? StringUtils.EMPTY : alarma.getTxtSubject());
                                            paramsTemplate.put(Constantes.Mail.Body.Alarmas.BODY_MAIL,
                                                    StringUtils.isBlank(alarma.getTxtTexto()) ? StringUtils.EMPTY : alarma.getTxtTexto());

                                            mdto = new MailDTO();

                                            mdto.setSubject(alarma.getTxtSubject());
                                            mdto.setMails(Arrays.asList(mails));

                                            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_ALARMA);
                                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                                mdto.setTemplate(param.getValor());
                                            } else {
                                                mdto.setTemplate(MailBusiness.TEMPLATE_DISK_ENVIO_ALARMA_GENERICO);
                                            }

                                            mdto.setParamsTemplate(paramsTemplate);

                                            mailBusiness.config();
                                            mailBusiness.sendMailAsync(mdto);
                                            contador++;
                                        }
                                    } else {
                                        if (StringUtils.containsIgnoreCase(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_SMSTO)) {
                                            String[] sms = StringUtils
                                                    .split(StringUtils.substring(StringUtils.replace(alarma.getTxtDirmail(), ";", ","), 6), ",");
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
                        } catch (BusinessException | RuleException | MailGosException e) {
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
        Long delay = null;
        StringBuilder sbuild = new StringBuilder();

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_SMS);
            if (paramgs != null && !StringUtils.isBlank(paramgs.getValor())) {
                delay = setDelay(paramgs.getValor());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        if (dto.getDatos() != null && !dto.getDatos().isEmpty()) {

            List<String> telefono = null;
            for (Map<String, String> item : dto.getDatos()) {
                String telefRegistro = item.get("TELEFONO");
                if (!StringUtils.isBlank(telefRegistro)) {
                    // usar un mapa con los codigos de clientes procesados. para los abonados
                    try {
                        if (delay != null) {
                            UtilsEnum.instance.sleep(delay);
                        }

                        telefono = new ArrayList<>();

                        telefRegistro = StringUtils.replace(StringUtils.replace(telefRegistro, " ", ""), "-", "");
                        if (!StringUtils.isBlank(telefRegistro)) {
                            String[] st = StringUtils.split(StringUtils.replace(telefRegistro, ",", ";"), ";");
                            for (String ele : st) {
                                ele = StringUtils.trim(ele);
                                if (UtilsEnum.instance.esTelefonoMovil(ele)) {
                                    telefono.add(ele);
                                    break;
                                }
                            }
                        }

                        if (!telefono.isEmpty()) {
                            SMSDTO sms = new SMSDTO();
                            String bodyParsed = dto.getTexto();
                            for (Entry<String, String> entry : item.entrySet()) {
                                bodyParsed = StringUtils.replace(bodyParsed, "{" + entry.getKey().trim() + "}", entry.getValue());
                            }
                            sms.setMensaje(bodyParsed);

                            for (String ntelf : telefono) {
                                sms.setDestinatario(ntelf);
                                smsFacade.enviarSMS(sms);
                            }
                            sbuild.append(String.valueOf(telefRegistro)).append(", ");
                        }
                    } catch (BusinessException | RuleException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        if (sbuild != null)
            logger.info(LOG_ENVIO + "{}", sbuild);

        mailNotificacion(dto.getMailNotificacion(), utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_CONSULTA_ASUNTO),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_CONSULTA_NOMBRE_PROCESO),
                (StringUtils.isBlank(dto.getTextoNotificacion()) ? "" : dto.getTextoNotificacion() + " ")
                        + (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
    }

    @Override
    public void enviarSmsBuscador(EnviarSmsBuscadorDTO dto) {
        Long delay = null;
        StringBuilder sbuild = new StringBuilder();

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_SMS);
            if (paramgs != null && !StringUtils.isBlank(paramgs.getValor())) {
                delay = setDelay(paramgs.getValor());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        List<ClienteCCDTO> clientes = null;

        if (dto.getFiltroCliente() != null) {
            try {
                dto.getFiltroCliente().setLimiteResultados(null);
                clientes = clienteCCBusiness.threadFind(dto.getFiltroCliente());
            } catch (Exception ex) {
                clientes = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        if (clientes != null && !clientes.isEmpty()) {
            ParamGSDTO pdto = null;
            try {
                pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMS_BUSCADOR_ADD_ABONADO);
            } catch (Exception ex) {
                pdto = null;
            }
            boolean anadirAbonados = pdto != null && !StringUtils.isBlank(pdto.getValor());

            List<String> telefono = null;
            String aux = null;
            for (ClienteCCDTO item : clientes) {
                // usar un mapa con los codigos de clientes procesados. para los abonados
                try {
                    if (delay != null) {
                        UtilsEnum.instance.sleep(delay);
                    }

                    telefono = new ArrayList<>();
                    aux = "";
                    if (!StringUtils.isEmpty(item.getTxtNumtelf1())) {
                        aux = StringUtils.trim(item.getTxtNumtelf1());
                    }
                    if (!StringUtils.isEmpty(item.getTxtNumtelf2())) {
                        aux += ";" + StringUtils.trim(item.getTxtNumtelf2());
                    }

                    aux = StringUtils.replace(StringUtils.replace(aux, " ", ""), "-", "");
                    if (!StringUtils.isBlank(aux)) {
                        String[] st = StringUtils.split(StringUtils.replace(aux, ",", ";"), ";");
                        for (String ele : st) {
                            ele = StringUtils.trim(ele);
                            if (UtilsEnum.instance.esTelefonoMovil(ele)) {
                                telefono.add(ele);
                                break;
                            }
                        }
                    }

                    if (anadirAbonados) {
                        // No es posible realizar la inyección con Spring ya que se producen una referencia circular
                        IAbonadosCCBusiness abonadosCCBusiness = ContextLoader.getCurrentWebApplicationContext()
                                .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS, IAbonadosCCBusiness.class);
                        List<String> abonadosTelefonos = abonadosCCBusiness.obtenerAbonadosTelefonos(new AbonadosCCDTO().setClienteObject(item));
                        if (abonadosTelefonos != null) {
                            for (String t : abonadosTelefonos)
                                telefono.add(t);
                        }
                    }

                    if (!telefono.isEmpty()) {
                        SMSDTO sms = new SMSDTO();
                        sms.setCliente(item.getName());
                        sms.setMensaje(dto.getTexto());
                        for (String ntelf : telefono) {
                            sms.setDestinatario(ntelf);
                            smsFacade.enviarSMS(sms);
                        }
                        sbuild.append(String.valueOf(item.getId())).append(", ");
                    }
                } catch (BusinessException | RuleException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        List<AbonadosCCDTO> abonados = null;

        if (dto.getFiltroAbonado() != null) {
            dto.getFiltroAbonado().setLimiteQuery(null);
            try {
                // No es posible realizar la inyección con Spring ya que se producen una referencia circular
                IAbonadosCCBusiness abonadosCCBusiness = ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS, IAbonadosCCBusiness.class);
                abonados = abonadosCCBusiness.threadFindGranular(dto.getFiltroAbonado());
            } catch (Exception ex) {
                abonados = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        Map<Long, Boolean> notificados = new HashMap<>();
        if (abonados != null && !abonados.isEmpty()) {
            String aux = "";
            List<String> telefono = null;
            for (AbonadosCCDTO item : abonados) {
                if (item.getCliente() != null && item.getCliente().getId() != null
                        && (!StringUtils.isBlank(item.getCliente().getTxtNumtelf1()) || !StringUtils.isBlank(item.getCliente().getTxtNumtelf2()))
                        && !notificados.containsKey(item.getCliente().getId())) {
                    notificados.put(item.getCliente().getId(), Boolean.TRUE);
                    try {
                        if (delay != null) {
                            UtilsEnum.instance.sleep(delay);
                        }

                        telefono = new ArrayList<>();
                        aux = "";
                        if (!StringUtils.isEmpty(item.getCliente().getTxtNumtelf1())) {
                            aux = StringUtils.trim(item.getCliente().getTxtNumtelf1());
                        }
                        if (!StringUtils.isEmpty(item.getCliente().getTxtNumtelf2())) {
                            aux += ";" + StringUtils.trim(item.getCliente().getTxtNumtelf2());
                        }

                        aux = StringUtils.replace(StringUtils.replace(aux, " ", ""), "-", "");
                        if (!StringUtils.isBlank(aux)) {
                            String[] st = StringUtils.split(StringUtils.replace(aux, ",", ";"), ";");
                            for (String ele : st) {
                                ele = StringUtils.trim(ele);

                                if (UtilsEnum.instance.esTelefonoMovil(ele)) {
                                    telefono.add(ele);
                                    break;
                                }
                            }
                        }

                        if (!telefono.isEmpty()) {
                            SMSDTO sms = new SMSDTO();
                            sms.setCliente(item.getCliente().getName());
                            sms.setMensaje(dto.getTexto());
                            for (String ntlef : telefono) {
                                sms.setDestinatario(ntlef);
                                smsFacade.enviarSMS(sms);
                            }
                            sbuild.append(String.valueOf(item.getCliente().getId())).append(", ");
                        }
                    } catch (BusinessException | RuleException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }

        if (sbuild != null)
            logger.info(LOG_ENVIO + "{}", sbuild);

        mailNotificacion(dto.getMailNotificacion(), utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_ASUNTO),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_SMS_BUSCADOR_NOMBRE_PROCESO),
                (StringUtils.isBlank(dto.getTextoNotificacion()) ? "" : dto.getTextoNotificacion() + " ")
                        + (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
    }

    @Override
    public void enviarCorreosBuscador(EnviarCorreosBuscadorDTO dto) {
        Long delay = null;
        Map<String, String> param = new HashMap<>();
        StringBuilder sbuild = new StringBuilder();
        param.put("body", dto.getCuerpo());

        try {
            ParamGSDTO paramgs = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (paramgs != null && !StringUtils.isBlank(paramgs.getValor())) {
                delay = setDelay(paramgs.getValor());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        String template = MailBusiness.TEMPLATE_DISK_ENVIO_MAIL_BUSCADOR;

        try {
            ParamGSDTO pdto;
            pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_BUSCADOR);
            if (pdto != null && !StringUtils.isBlank(pdto.getValor())) {
                template = pdto.getValor();
            }
        } catch (BusinessException bex) {
            logger.error(bex.getMessage(), bex);
        }

        List<ClienteCCDTO> clientes = null;

        if (dto.getFiltroCliente() != null) {
            try {
                dto.getFiltroCliente().setLimiteResultados(null);
                clientes = clienteCCBusiness.threadFind(dto.getFiltroCliente());
            } catch (Exception ex) {
                clientes = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        if (clientes != null && !clientes.isEmpty()) {
            MailDTO mdto = null;
            for (ClienteCCDTO item : clientes) {
                // usar un mapa con los codigos de clientes procesados. para los abonados
                try {
                    if (!StringUtils.isBlank(item.getTxtEmail())) {

                        if (delay != null) {
                            UtilsEnum.instance.sleep(delay);
                        }

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(dto.getAsunto());

                        String[] listMail = StringUtils.split(StringUtils.replace(item.getTxtEmail(), ",", ";"), ";");
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            for (String sm : listMail) {
                                if (EmailValidator.instance.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

                        mdto.setParamsTemplate(param);

                        if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                            List<AttachementDTO> atdto = new ArrayList<>();

                            for (AdjuntoDTO e : dto.getAdjuntos()) {
                                atdto.add(new AttachementDTO(e.getName(), e.getData()));
                            }

                            mdto.setAttachements(atdto);
                        }

                        mailBusiness.config();
                        mailBusiness.sendMail(mdto);

                        sbuild.append(String.valueOf(item.getId())).append(", ");
                    }
                } catch (MailGosException | BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        List<AbonadosCCDTO> abonados = null;

        if (dto.getFiltroAbonado() != null) {
            dto.getFiltroAbonado().setLimiteQuery(null);
            try {
                // No es posible realizar la inyección con Spring ya que se producen una referencia circular
                IAbonadosCCBusiness abonadosCCBusiness = ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ABONADO_BUSINESS, IAbonadosCCBusiness.class);
                abonados = abonadosCCBusiness.threadFindGranular(dto.getFiltroAbonado());
            } catch (Exception ex) {
                abonados = null;
                logger.error(ex.getMessage(), ex);
            }
        }

        Map<Long, Boolean> notificados = new HashMap<>();
        if (abonados != null && !abonados.isEmpty()) {
            MailDTO mdto = null;
            for (AbonadosCCDTO item : abonados) {
                try {
                    if (item.getCliente() != null && item.getCliente().getId() != null && !StringUtils.isBlank(item.getCliente().getTxtEmail())
                            && !notificados.containsKey(item.getCliente().getId())) {
                        notificados.put(item.getCliente().getId(), Boolean.TRUE);

                        if (delay != null) {
                            UtilsEnum.instance.sleep(delay);
                        }

                        mdto = new MailDTO();
                        mdto.setTemplate(template);
                        mdto.setSubject(dto.getAsunto());

                        String[] listMail = StringUtils.split(StringUtils.replace(item.getCliente().getTxtEmail(), ",", ";"), ";");
                        if (listMail != null && listMail.length > 0) {
                            mdto.setMails(new ArrayList<>());
                            for (String sm : listMail) {
                                if (EmailValidator.instance.validarMail(sm)) {
                                    mdto.getMails().add(sm);
                                }
                            }
                        }

                        mdto.setParamsTemplate(param);

                        if (dto.getAdjuntos() != null && !dto.getAdjuntos().isEmpty()) {
                            List<AttachementDTO> atdto = new ArrayList<>();

                            for (AdjuntoDTO e : dto.getAdjuntos()) {
                                atdto.add(new AttachementDTO(e.getName(), e.getData()));
                            }

                            mdto.setAttachements(atdto);
                        }

                        mailBusiness.config();
                        mailBusiness.sendMail(mdto);

                        sbuild.append(String.valueOf(item.getCliente().getId())).append(", ");
                    }
                } catch (MailGosException | BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        if (sbuild != null)
            logger.info(LOG_ENVIO + "{}", sbuild);

        mailNotificacion(dto.getMailNotificacion(),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_ASUNTO),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_ENVIO_MAIL_BUSCADOR_NOMBRE_PROCESO),
                (StringUtils.isBlank(dto.getTextoNotificacion()) ? "" : dto.getTextoNotificacion() + " ")
                        + (sbuild.length() > 0 ? sbuild.substring(0, sbuild.length() - 2) : "-"));
    }

    private void mailNotificacion(String mailNotificacion, String asunto, String nombreProceso, String detalleProceso) {
        if (!StringUtils.isBlank(mailNotificacion)) {
            Map<String, String> valores = new HashMap<>();
            valores.put("nombre_proceso", nombreProceso);
            valores.put("detalle_proceso", detalleProceso);

            MailDTO mail = new MailDTO();

            mail.setTemplate(MailBusiness.TEMPLATE_RESOURCES_NOTIFICACION_PROCESO_FINALIZADO);
            mail.setSubject(asunto);
            mail.setMails(Arrays.asList(mailNotificacion));
            mail.setParamsTemplate(valores);

            try {
                mailBusiness.config();
                mailBusiness.sendMail(mail);
            } catch (MailGosException | BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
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
}
