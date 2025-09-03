package es.gossan.kernel.app.sp.incidencias.business;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EnvioNotificacionInicidenciaDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasFirmasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;
import es.gossan.common.dto.app.sp.incidencias.SubIncidenciaSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.it.google.api.IGoogleCalendarFacade;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.re.informes.business.IReportingBusiness;
import es.gossan.kernel.app.sp.data.business.IAsignacionesSPBusiness;
import es.gossan.kernel.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.kernel.app.sp.data.business.IEstadosSPBusiness;
import es.gossan.kernel.app.sp.data.business.INotificacionesSPBusiness;
import es.gossan.kernel.app.sp.data.business.IPrioridadesSPBusiness;
import es.gossan.kernel.app.sp.data.business.ITiposSPBusiness;
import es.gossan.kernel.app.sp.data.business.ITrabajosSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.lucene.business.ILuceneIncidenceBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasPasosSPBusiness extends AdapterBasicBusiness<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper>
        implements IIncidenciasPasosSPBusiness {

    private static final long serialVersionUID = -1763079535925166883L;

    private static final Logger logger = LoggerFactory.getLogger(IncidenciasPasosSPBusiness.class);

    private transient IContextApp contextApp;
    private transient GosSecurity gosSecurity;
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    private IIncidenciasAsignacionesSPBusiness incidenciasAsignacionesSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private INotificacionesSPBusiness notificacionesSPBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private transient IMailBusiness mailBusiness;
    private transient IReportingBusiness reportingBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private ISubIncidenciaSPBusiness subIncidenciaSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private transient ILuceneIncidenceBusiness luceneIncidenceBusiness;
    private IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness;
    private IPDARertornoSPBusiness pdaRertornoSPBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ILogCCBusiness logCCBusiness;
    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;
    private IGoogleCalendarFacade googleCalendarFacade;

    // Business que generan ciclos
    private IClienteCCBusiness cicloClienteCCBusiness;
    private ICarteraCOBusiness cicloCarteraCOBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityCreate(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_INCIDENCIAS)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_INCIDENCIAS)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_INCIDENCIAS)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    private void validaIncidencia(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.INC_VAL_ASIGNACION_TECNICO))
                && (dto.getAsignaciones() == null || dto.getAsignaciones().isEmpty())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_ASIGNACIONES));
        }

        if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.INC_VAL_OBL_ACCION_CORRECTIVA))
                && StringUtils.isBlank(dto.getTxtAccion())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_ACCION_CORRECTIVA_OBL));
        }

        if (StringUtils.equalsIgnoreCase("1", paramGSBusiness.obtenerValor(FinalParamGSEnum.INC_VAL_FEC_CITA)) && dto.getFecCita() != null) {

            if (dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
                IncidenciasPasosSPDTO original;
                try {
                    original = getDao().getById(new IncidenciasPasosSPDTO(dto.getIncidencia().getId()));
                } catch (SQLException | GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
                if ((original.getFecCita() == null || UtilsEnum.instance.compararFechas(original.getFecCita(), dto.getFecCita()) != 0)
                        && UtilsEnum.instance.compararFechas(dto.getFecCita(), new Date()) < 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_FECHA_CITA));
                }
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFecCita(), new Date()) < 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_FECHA_CITA));
                }
            }
        }

        // Verifico si es necesario un documento adjunto
        if (dto.getEstado().getId().equals(EstadosSPEnum.FINAL.getValue())) {
            TiposSPDTO tipo = tiposSPBusiness.findById(new TiposSPDTO(dto.getTipo().getId()));

            if (tipo != null && !tipo.getbFinalizarSinDocumentos() && dto.getDocumentos().isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_FALTA_DOCUMENTO_ADJUNTO_PARA_CERRAR));
            }
        }
    }

    @Override
    protected void beforeCreate(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validaIncidencia(dto);
        dto.setCodSeq(1l);
        dto.setUsuario(contextApp.getUser().getUsername());
        if (dto.getFecIntroduccion() == null) {
            dto.setFecIntroduccion(new Date());
        }
        incidenciasSPBusiness.create(dto.getIncidencia());
    }

    @Override
    protected void afterCreate(IncidenciasPasosSPDTO dto, IncidenciasPasosSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsignacionesSPDTO asig : dto.getAsignaciones()) {
                incidenciasAsignacionesSPBusiness.create(new IncidenciasAsignacionesSPDTO(dto, asig));
            }
        }

        if (dto.getAlarma() != null) {
            alarmasRABusiness.create(dto.getAlarma());
        }

        if (dto.getDocumentos() != null && !dto.getDocumentos().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentos()) {
                if (item.getId() == null) {
                    item.setCodCliente(0l);
                    item.setCodIncidencia(dto.getIncidencia().getId());
                    gestionDocumentalCCBusiness.create(item);
                }
            }
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            IncidenciasAtributosSPDTO elemento = null;
            for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                elemento = SerializationUtils.clone(item);
                elemento.setTxtValor(item.getTxtValor());
                elemento.setIncidencia(dto.getIncidencia());
                incidenciasAtributosSPBusiness.create(elemento);
            }
        }

        if (dto.getDocumentosEliminados() != null && !dto.getDocumentosEliminados().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentosEliminados()) {
                gestionDocumentalCCBusiness.delete(item);
            }
        }

        if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {

            EnvioNotificacionInicidenciaDTO enviarNotificacion = null;

            if (dto.getEnvioNotificacion() != null)
                enviarNotificacion = new EnvioNotificacionInicidenciaDTO(dto.getEnvioNotificacion().getActive());

            for (IncidenciasPasosSPDTO i : dto.getSubIncidencias()) {
                i.setEnvioNotificacion(enviarNotificacion);
                create(i);
                subIncidenciaSPBusiness.create(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), i.getIncidencia().getId()));
            }
        }

        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_KEY);
        if (p != null && !StringUtils.isBlank(p.getValor())) {
            if (dto.getFecCita() != null) {
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    googleCalendarFacade.addEvent(dto);
                }
            } else {
                // miramos si existe y si es así borramos
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    googleCalendarFacade.removeEvent(dto);
                }
            }
        }

        // Obtenemos la incidencia desde BD para traernos todos los datos necesarios para lucene
        luceneIncidenceBusiness.createDocument(find(new IncidenciasPasosSPDTO(created.getIncidencia().getId())).get(0));

        enviarNotificacionesAlGuardarIncidencia(dto);

        LogCCDTO log = LogCCBusiness.getIncidenciasPasosASLogCCBusiness(created);
        log.setClass(IncidenciasPasosSPBusiness.class);
        log.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        logCCBusiness.create(log);
    }

    private void enviarNotificacionesAlGuardarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getEnvioNotificacion() != null && Boolean.TRUE.equals(dto.getEnvioNotificacion().getActive())) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_NOTIF_INCIDENCIA);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {

                Optional<AsignacionesSPDTO> comercial = recuperarComercial(dto);
                if (comercial.isPresent()) {
                    if (dto.getAsignaciones() == null || dto.getAsignaciones().isEmpty())
                        dto.setAsignaciones(new ArrayList<>());
                    else {
                        List<AsignacionesSPDTO> l = new ArrayList<>();
                        l.addAll(dto.getAsignaciones());
                        dto.setAsignaciones(l);
                    }
                    dto.getAsignaciones().add(comercial.get());
                }

                if (StringUtils.isBlank(dto.getEnvioNotificacion().getPrefix())) {
                    lanzarNotificaciones(dto);
                } else {
                    lanzarNotificaciones(dto, dto.getEnvioNotificacion().getPrefix());
                }

            }
        }
    }

    private Optional<AsignacionesSPDTO> recuperarComercial(IncidenciasPasosSPDTO incidencia) {
        try {
            ClienteAtributoCCDTO atributoComercial = clienteAtributoCCBusiness.findById(
                    new ClienteAtributoCCDTO(incidencia.getIncidencia().getCliente(), new AtributosDTO(Constantes.Atributos.Cliente.COMERCIAL, "")),
                    false);
            if (atributoComercial != null && !StringUtils.isBlank(atributoComercial.getValue())
                    && EmailValidator.instance.validarMail(StringUtils.trim(atributoComercial.getValue()))) {
                String mail = StringUtils.trim(atributoComercial.getValue());
                return Optional.of(new AsignacionesSPDTO(null, mail, mail));
            }
        } catch (Exception ex) {
            logger.debug(ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    @Override
    protected IncidenciasPasosSPDTO beforeFind(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        dto = super.beforeFind(dto);

        if (dto.getIncidencia() == null) {
            dto.setIncidencia(new IncidenciasSPDTO());
        }

        if (dto.getIncidencia().getCliente() == null) {
            dto.getIncidencia().setCliente(new ClienteCCDTO());
        }

        GosUserDTO gu = contextApp.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty() && dto.getIncidencia() != null) {
            dto.getIncidencia().getCliente().setListadoDominio(gu.getDominios());
        }

        return dto;
    }

    @Override
    public void lanzarNotificaciones(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException {
        lanzarNotificaciones(dto, "");
    }

    @Override
    public void lanzarNotificaciones(IncidenciasPasosSPDTO dto, String preSubject) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = null;
        String parteTrabajo = null;
        String envioServiceTonic = null;
        String[] mailServiceTonic = null;

        /*
         * Verifico que está configurado que puedo enviar las notificaciones
         */
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_NOTIF_INCIDENCIA);
        if (param == null || StringUtils.isEmpty(param.getValor())) {
            return;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_TEMPLATE_SERIVCETONIC);
        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            envioServiceTonic = param.getValor();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_MAIL_SERIVCETONIC);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                mailServiceTonic = param.getValorMultiple();
            }
        }

        NotificacionesSPDTO notif = new NotificacionesSPDTO();
        notif.setEstado(dto.getEstado());
        notif.setTipo(dto.getTipo());
        notif.setTrabajo(dto.getTrabajo());

        notif = notificacionesSPBusiness.obtenerNotificacion(notif);

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ENVIO_EMAIL_INCIDENCIA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            parteTrabajo = StringUtils.trim(param.getValor());
        }

        if (notif != null || !StringUtils.isBlank(parteTrabajo)) {
            String sep = ": ";
            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
            MailDTO mdto = new MailDTO();
            Map<String, String> map = new HashMap<>();

            if (dto.getTipo() != null && dto.getTipo().getId() != null && StringUtils.isBlank(dto.getTipo().getName())) {
                dto.setTipo(tiposSPBusiness.findById(dto.getTipo()));
            }

            if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                mdto.setSubject(preSubject + notif.getAsunto());
            } else {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ENVIO_EMAIL_INCIDENCIA_ASUNTO_TIPO);
                if (param == null || StringUtils.isBlank(param.getValor()) || dto.getTipo() == null || StringUtils.isBlank(dto.getTipo().getName())) {
                    mdto.setSubject(preSubject + utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_NUM) + sep
                            + String.valueOf(dto.getIncidencia().getId()));
                } else {
                    mdto.setSubject(preSubject + dto.getTipo().getName() + sep + String.valueOf(dto.getIncidencia().getId()));
                }

            }

            if (notif != null && !StringUtils.isBlank(notif.getPlantilla())) {
                mdto.setTemplate(new FileDTO(notif.getPlantilla()));
            } else {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_NOTIFICACION);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mdto.setTemplate(new FileDTO(param.getValor()));
                } else {
                    mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.FILE));
                }
            }

            mdto.setMails(new ArrayList<>());
            if (notif != null && notif.getIndCliente() != null && notif.getIndCliente().intValue() == 1) {
                if (!StringUtils.isBlank(dto.getIncidencia().getCliente().getTxtEmail())) {
                    for (String m : UtilsEnum.instance.tokenizer(dto.getIncidencia().getCliente().getTxtEmail()))
                        if (!StringUtils.isBlank(m))
                            mdto.getMails().add(StringUtils.trim(m));
                }
            } else {
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    for (AsignacionesSPDTO item : dto.getAsignaciones()) {
                        if (!StringUtils.isBlank(item.getEmail())) {
                            for (String m : UtilsEnum.instance.tokenizer(item.getEmail())) {
                                if (EmailValidator.instance.validarMail(m)) {
                                    mdto.getMails().add(m);
                                }
                            }
                        }
                    }
                }

                /*
                 * Añador la dirección de envío por defecto
                 */
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_ENVIO_MAIL_DEFECTO);
                if (param != null && !StringUtils.isEmpty(param.getValor())) {
                    if (mdto.getBccmails() == null)
                        mdto.setBccmails(new ArrayList<>());

                    for (String m : UtilsEnum.instance.tokenizer(param.getValor())) {
                        if (EmailValidator.instance.validarMail(m)) {
                            mdto.getBccmails().add(m);
                        }
                    }
                }
            }

            if ((mdto.getMails() != null && !mdto.getMails().isEmpty()) || (mdto.getBccmails() != null && !mdto.getBccmails().isEmpty())) {
                // parametros
                map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_INCIDENCIA, mdto.getSubject());
                map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_SOLO_INCIDENCIA,
                        String.valueOf(dto.getIncidencia().getId()));

                map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_CLIENTE,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_CLIENTE) + sep
                                + String.valueOf(dto.getIncidencia().getCliente().getId()));
                map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_SOLO_CLIENTE,
                        String.valueOf(dto.getIncidencia().getCliente().getId()));

                map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_NOMBRE_CLIENTE,
                        dto.getIncidencia().getCliente().getTxtNombre());

                if (dto.getIncidencia().getAbonado() != null) {
                    if (StringUtils.isNotBlank(dto.getIncidencia().getAbonado().getTxtTerminal())) {
                        map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_ABONADO,
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ABONADO) + sep
                                        + dto.getIncidencia().getAbonado().getTxtTerminal());
                    }

                    if (dto.getIncidencia().getAbonado().getDireccion() != null) {
                        map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_DIRECCION,
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_DIRECCION) + sep
                                        + DireccionFormatter.generarDireccion(dto.getIncidencia().getAbonado().getDireccion(),
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE)));
                    }
                }

                if (dto.getEstado() != null) {

                    if (StringUtils.isBlank(dto.getEstado().getName()) && dto.getEstado().getId() != null) {
                        dto.setEstado(estadosSPBusiness.findById(dto.getEstado()));
                    }

                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_ESTADO,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ESTADO) + sep + dto.getEstado().getName());
                }

                if (dto.getTrabajo() != null) {

                    if (StringUtils.isBlank(dto.getTrabajo().getName()) && dto.getTrabajo().getId() != null) {
                        dto.setTrabajo(trabajosSPBusiness.findById(dto.getTrabajo()));
                    }

                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_TRABAJO,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_TRABAJO) + sep + dto.getTrabajo().getName());
                }

                if (dto.getPrioridad() != null) {

                    if (StringUtils.isBlank(dto.getPrioridad().getName()) && dto.getPrioridad().getId() != null) {
                        dto.setPrioridad(prioridadesSPBusiness.findById(dto.getPrioridad()));
                    }

                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_PRIORIDAD,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_PRIORIDAD) + sep + dto.getPrioridad().getName());
                }

                if (dto.getTipo() != null && !StringUtils.isBlank(dto.getTipo().getName())) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_RAZON,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_RAZON) + sep + dto.getTipo().getName());
                }

                if (dto.getFecCita() != null) {
                    String hora = "";
                    if (!StringUtils.isBlank(dto.getHoraCita()) && dto.getHoraCita().trim().length() >= 6) {
                        String aux = dto.getHoraCita().trim();
                        hora = aux.substring(0, 2) + ":" + aux.substring(2, 4) + ":" + aux.substring(4);
                    }
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_CITA,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_CITA) + sep + sdf.format(dto.getFecCita()) + " "
                                    + hora);
                }

                if (!StringUtils.isBlank(dto.getTxtDescripcion())) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_DESCRIPCION,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_DESCRIPCION) + sep + dto.getTxtDescripcion());
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_SOLO_DESCRIPCION, dto.getTxtDescripcion());
                }

                if (!StringUtils.isBlank(dto.getTxtAccion())) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_ACCION_CORRECTIVA,
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ACCION_CORRECTIVA) + sep + dto.getTxtAccion());
                }

                if (dto.getFecIntroduccion() != null) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_SOLO_FECHA_INTRODUCCION,
                            sdf.format(dto.getFecIntroduccion()));
                }

                if (dto.getIncidencia().getCliente().getCatCliente() != null
                        && !StringUtils.isBlank(dto.getIncidencia().getCliente().getCatCliente().getName())) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_SOLO_TXT_CATEGORIA_CLIENTE,
                            dto.getIncidencia().getCliente().getCatCliente().getName());
                }

                if (dto.getIncidencia().getFactura() != null && !StringUtils.isBlank(dto.getIncidencia().getFactura().getNumFactura())) {
                    map.put(Constantes.Mail.Templates.EnvioNotificacionGenericoIncidencias.BODY_KEY_FACTURA,
                            String.valueOf(dto.getIncidencia().getFactura().getNumFactura()));
                }

                FileDTO attach = new FileDTO();
                attach.setName("I" + dto.getIncidencia().getId() + ".pdf");

                if (notif != null) {
                    if (notif.getInforme() != null && !StringUtils.isBlank(notif.getInforme().getFichero())) {
                        try {
                            attach.setData(generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId()));
                        } catch (Exception e) {
                            attach.setData(null);
                            logger.error(e.getMessage(), e);
                        }
                    }
                } else {
                    try {
                        attach.setData(generarInforme(parteTrabajo, dto.getIncidencia().getId()));
                    } catch (Exception e) {
                        attach.setData(null);
                        logger.error(e.getMessage(), e);
                    }
                }

                mdto.setParamsTemplate(map);

                if (attach.getData() != null) {
                    mdto.setAttachements(Collections.singletonList(attach));
                }

                try {
                    mailBusiness.configFromGsParam();
                    mailBusiness.sendMail(mdto);

                    if (!StringUtils.isBlank(envioServiceTonic)) {
                        mdto.setTemplate(new FileDTO(envioServiceTonic));
                        mdto.setBccmails(new ArrayList<>());
                        mdto.setCcmails(Arrays.asList(mailServiceTonic));

                        mailBusiness.sendMail(mdto);
                    }
                } catch (Exception mge) {
                    logger.error(mge.getMessage(), mge);
                }

            }
        }
    }

    @Override
    public byte[] generarInforme(String informe, Long codIncidencia) throws BusinessException, RuleException, ApiException {
        byte[] result = null;
        ReportingDTO repoDto = new ReportingDTO();
        repoDto.setName(informe);
        repoDto.setTipo(TipoReportingEnum.PDF);

        repoDto.setFieldItem(new ArrayList<>());
        repoDto.getFieldItem().add(new FieldItemDTO(FieldTypeParser.ENTERO, "COD_INCIDENCIA", String.valueOf(codIncidencia)));

        StreamDTO stream = reportingBusiness.generarInforme(repoDto);
        if (stream != null && stream.getStream() != null) {
            result = stream.getStream();
        }
        return result;
    }

    private byte[] generarParteConFirma(Long codIncidencia, byte[] firma) throws BusinessException, RuleException, ApiException {
        byte[] result = null;
        ReportingDTO repoDto = new ReportingDTO();
        repoDto.setName(Constantes.App.PARTE_TRABAJO);
        repoDto.setTipo(TipoReportingEnum.PDF);

        repoDto.setFieldItem(new ArrayList<>());
        repoDto.getFieldItem().add(new FieldItemDTO(FieldTypeParser.ENTERO, "COD_INCIDENCIA", String.valueOf(codIncidencia)));
        repoDto.getFieldItem().add(new FieldItemDTO("FIRMA", new ByteArrayInputStream(firma)));

        StreamDTO stream = reportingBusiness.generarInforme(repoDto);
        if (stream != null && stream.getStream() != null) {
            result = stream.getStream();
        }
        return result;
    }

    @Override
    protected void beforeModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

        if (dto.getCodSeq() == null || !dto.getCodSeq().equals(this.obtenerCodSecMax(dto))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_INCIDENCIA_AVISO_MODIFICADA));
        }

        validaIncidencia(dto);
    }

    @Override
    protected IncidenciasPasosSPDTO doModify(IncidenciasPasosSPDTO dto) throws BusinessInternalException {
        IncidenciasPasosSPDTO ipasos = doFindById(dto);
        if (ipasos == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        if (ipasos.getEstado() != null && ipasos.getEstado().getId() != null && !ipasos.getEstado().getId().equals(EstadosSPEnum.FINAL.getValue())
                && dto.getEstado() != null && dto.getEstado().getId() != null && dto.getEstado().getId().equals(EstadosSPEnum.FINAL.getValue())
                && !gosSecurity.tienePermiso(GosPermisosEnum.CERRAR_INCIDENCIA)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_INCIDENCIA_AVISO_ESTADO_FINAL));
        }

        if (!UtilsEnum.instance.equalsBASICDTO(dto.getIncidencia().getAbonado(), ipasos.getIncidencia().getAbonado())
                || !UtilsEnum.instance.equalsObject(dto.getIncidencia().getCodPlantilla(), ipasos.getIncidencia().getCodPlantilla())) {
            incidenciasSPBusiness.modify(dto.getIncidencia());
            ipasos.getIncidencia().setAbonado(dto.getIncidencia().getAbonado());
        }

        if (!IncidenciasPasosSPDTO.equalIncidencias(dto, ipasos)) {
            dto.setModificado(Boolean.TRUE);
            dto.setCodSeq(dto.getCodSeq() + 1);
            dto.setFecIntroduccion(new Date());
            dto.setUsuario(contextApp.getUser().getUsername());
            return super.doCreate(dto);
        } else {
            dto.setModificado(Boolean.FALSE);
            return dto;
        }
    }

    @Override
    protected void afterModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        if (Boolean.TRUE.equals(dto.getModificado()) && dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsignacionesSPDTO asig : dto.getAsignaciones()) {
                incidenciasAsignacionesSPBusiness.create(new IncidenciasAsignacionesSPDTO(dto, asig));
            }
        }

        if (dto.getAlarma() != null) {
            alarmasRABusiness.create(dto.getAlarma());
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            IncidenciasAtributosSPDTO elemento = null;
            for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                if (item.getIncidencia() == null) {
                    if (!StringUtils.isBlank(item.getTxtValor())) {
                        elemento = SerializationUtils.clone(item);
                        elemento.setTxtValor(item.getTxtValor());
                        elemento.setIncidencia(dto.getIncidencia());
                        incidenciasAtributosSPBusiness.create(elemento);
                    }
                } else {
                    if (!StringUtils.isBlank(item.getTxtValor())) {
                        incidenciasAtributosSPBusiness.modify(item);
                    } else {
                        incidenciasAtributosSPBusiness.delete(item);
                    }
                }
            }
        }

        if (dto.getDocumentos() != null && !dto.getDocumentos().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentos()) {
                if (item.getId() == null) {
                    item.setCodCliente(0l);
                    item.setCodIncidencia(dto.getIncidencia().getId());
                    gestionDocumentalCCBusiness.create(item);
                }
            }
        }

        if (dto.getDocumentosEliminados() != null && !dto.getDocumentosEliminados().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentosEliminados()) {
                gestionDocumentalCCBusiness.delete(item);
            }
        }

        if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {
            List<SubIncidenciaSPDTO> silist = subIncidenciaSPBusiness.find(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), null));
            Map<Long, SubIncidenciaSPDTO> map = new HashMap<>();
            if (silist != null) {
                for (SubIncidenciaSPDTO item : silist) {
                    map.put(item.getCodSubIncidencia(), item);
                }
            }

            for (IncidenciasPasosSPDTO i : dto.getSubIncidencias()) {
                if (Boolean.TRUE.equals(i.getCheckEstado())) {
                    i.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
                }
                if (i.getIncidencia() != null && i.getIncidencia().getId() != null) {
                    if (map.containsKey(i.getIncidencia().getId())) {
                        map.remove(i.getIncidencia().getId());
                    }
                    IncidenciasPasosSPDTO subincidenciaOriginal = findById(i);

                    if (subincidenciaOriginal == null || !subincidenciaOriginal.getCodSeq().equals(i.getCodSeq()))
                        throw new RuleException("Error validacion subincidencia modificada");

                    if (dto.getEnvioNotificacion() != null && Boolean.TRUE.equals(dto.getEnvioNotificacion().getActive())
                            && hayCambiosEnSubIncidenciasParaLanzarNotificaciones(subincidenciaOriginal, i)) {
                        i.setEnvioNotificacion(new EnvioNotificacionInicidenciaDTO(Boolean.TRUE));
                    }
                    modify(i);
                } else {

                    if (dto.getEnvioNotificacion() != null)
                        i.setEnvioNotificacion(new EnvioNotificacionInicidenciaDTO(dto.getEnvioNotificacion().getActive()));
                    create(i);
                    subIncidenciaSPBusiness.create(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), i.getIncidencia().getId()));
                }
            }

            // borramos los que se han desvinculado
            if (!map.isEmpty()) {
                for (SubIncidenciaSPDTO ele : map.values()) {
                    subIncidenciaSPBusiness.delete(ele);
                    delete(new IncidenciasPasosSPDTO(ele.getCodSubIncidencia()));
                }
            }
        }

        // Obtenemos la incidencia desde BD para traernos todos los datos necesarios para lucene
        luceneIncidenceBusiness.updateDocument(find(new IncidenciasPasosSPDTO(dto.getIncidencia().getId())).get(0));

        enviarNotificacionesAlGuardarIncidencia(dto);

        LogCCDTO log = LogCCBusiness.getIncidenciasPasosASLogCCBusiness(dto);
        log.setClass(IncidenciasPasosSPBusiness.class);
        log.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        logCCBusiness.create(log);
    }

    private boolean hayCambiosEnSubIncidenciasParaLanzarNotificaciones(IncidenciasPasosSPDTO original, IncidenciasPasosSPDTO actual) {
        // el estado es diferente
        if (!original.getEstado().getId().equals(actual.getEstado().getId()))
            return true;

        // las asignaciones han cambiado.
        if (original.getAsignaciones() == null && actual.getAsignaciones() != null
                || original.getAsignaciones() != null && actual.getAsignaciones() == null || original.getAsignaciones() != null
                        && actual.getAsignaciones() != null && original.getAsignaciones().size() != actual.getAsignaciones().size())
            return true;

        for (AsignacionesSPDTO a : actual.getAsignaciones()) {
            for (AsignacionesSPDTO b : original.getAsignaciones()) {
                if (!b.getId().equals(a.getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
            try {
                getDao().avanzarIncidencia(dto);

                dto = this.getDao().getById(dto);

                incidenciasAsignacionesSPBusiness.actualizarIncidenciasAsignaciones(new IncidenciasAsignacionesSPDTO(dto, null));
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.PARAMETROS_INCORRECTOS);
        }
    }

    @Override
    public void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null && dto.getTrabajo() != null
                && dto.getTrabajo().getId() != null && dto.getCodSeq() != null) {
            try {
                Long codsecPrevio = dto.getCodSeq();
                getDao().anvanzarIncidenciaTrabajo(dto);
                IncidenciasAsignacionesSPDTO asig = new IncidenciasAsignacionesSPDTO();
                asig.setIncidenciaPaso(new IncidenciasPasosSPDTO(dto.getIncidencia().getId()));
                asig.getIncidenciaPaso().setCodSeq(codsecPrevio);
                // inserta lso registros para la incidencia avanzada. cod_sec, cod_incidencia
                incidenciasAsignacionesSPBusiness.actualizarIncidenciasAsignaciones(asig);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.PARAMETROS_INCORRECTOS);
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getTrabajo() != null && dto.getTrabajo().getId() != null && dto.getNumdias() != null
                && dto.getNumdias().longValue() > 0) {
            try {
                return getDao().obtenerIncidenciasPorTrabajo(dto);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.PARAMETROS_INCORRECTOS);
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
            try {
                return getDao().obtenerHistorico(dto);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.PARAMETROS_INCORRECTOS);
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIniCal() != null && dto.getFinCal() != null) {
            try {
                return getDao().calendarioIncidencias(dto);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.PARAMETROS_INCORRECTOS);
        }
    }

    @Override
    protected void beforeFindById(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getTipo() == null || dto.getTipo().getId() == null || dto.getEstado() == null || dto.getEstado().getId() == null
                || dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getCodAsignacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerIncidenciasDevolucionesComunicacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws BusinessException {
        List<IncidenciasPasosSPDTO> list = null;
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            try {

                if (dto.getIncidencia() == null) {
                    dto.setIncidencia(new IncidenciasSPDTO());
                }

                if (dto.getIncidencia().getCliente() == null) {
                    dto.getIncidencia().setCliente(new ClienteCCDTO());
                }

                list = getDao().find4Home(dto);
                if (list != null && !list.isEmpty()) {
                    List<AsignacionesSPDTO> ntec = null;
                    StringBuilder sbuild = null;
                    for (IncidenciasPasosSPDTO i : list) {
                        ntec = asignacionesSPBusiness.obtenerAsignacionesIncidencias(
                                AsignacionesSPDTO.builder().codIncidencia(i.getIncidencia().getId()).codSeq(i.getCodSeq()).build());
                        if (ntec != null && !ntec.isEmpty()) {
                            sbuild = new StringBuilder();
                            for (AsignacionesSPDTO ele : ntec) {
                                sbuild.append(", ").append(ele.getName());
                            }
                            i.setTxtAsignaciones(sbuild.substring(2));
                            i.setAsignaciones(ntec);
                        }
                    }
                }
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
        return list;
    }

    @Override
    public Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerCodSecMax(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void beforeDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            if (getDao().erasable(dto).longValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        incidenciasSPBusiness.delete(dto.getIncidencia());
        incidenciasAsignacionesSPBusiness.deleteIncidencia(dto.getIncidencia().getId());

        List<GestionDocumentalCCDTO> listDocumentos = gestionDocumentalCCBusiness
                .find(GestionDocumentalCCDTO.builder().codIncidencia(dto.getIncidencia().getId()).build());
        if (listDocumentos != null && !listDocumentos.isEmpty()) {
            for (GestionDocumentalCCDTO documentoLoop : listDocumentos) {
                gestionDocumentalCCBusiness.delete(documentoLoop);
            }
        }

        List<IncidenciasAtributosSPDTO> listAtributos = incidenciasAtributosSPBusiness
                .find(IncidenciasAtributosSPDTO.builder().incidencia(dto.getIncidencia()).build());
        if (listAtributos != null && !listAtributos.isEmpty()) {
            for (IncidenciasAtributosSPDTO atributoLoop : listAtributos) {
                incidenciasAtributosSPBusiness.delete(atributoLoop);
            }
        }

        IncidenciasFirmasSPDTO firmaFilter = new IncidenciasFirmasSPDTO();
        firmaFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<IncidenciasFirmasSPDTO> listFirmas = incidenciasFirmasSPBusiness.find(firmaFilter);
        if (listFirmas != null && !listFirmas.isEmpty()) {
            for (IncidenciasFirmasSPDTO firmaLoop : listFirmas) {
                incidenciasFirmasSPBusiness.delete(firmaLoop);
            }
        }

        PDARertornoSPDTO pdaFilter = new PDARertornoSPDTO();
        pdaFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<PDARertornoSPDTO> listPda = pdaRertornoSPBusiness.find(pdaFilter);
        if (listPda != null && !listPda.isEmpty()) {
            for (PDARertornoSPDTO pdaLoop : listPda) {
                pdaRertornoSPBusiness.delete(pdaLoop);
            }
        }

        IntroCarteraCODTO introCarteraFilter = new IntroCarteraCODTO();
        introCarteraFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<IntroCarteraCODTO> listIntroCartera = introCarteraCOBusiness.find(introCarteraFilter);
        if (listIntroCartera != null && !listIntroCartera.isEmpty()) {
            for (IntroCarteraCODTO introCarteraLoop : listIntroCartera) {
                introCarteraLoop.setCodIncidencia(null);
                introCarteraCOBusiness.updateIncidencia(introCarteraLoop);
            }
        }

        // Eliminamos la posible entrada que haya en subIncidencia, suponiendo de que la incidencia que estamos borrando es una subincidencia.
        SubIncidenciaSPDTO subIncidenciaFilterDelete = new SubIncidenciaSPDTO();
        subIncidenciaFilterDelete.setCodSubIncidencia(dto.getIncidencia().getId());
        subIncidenciaSPBusiness.delete(subIncidenciaFilterDelete);

        // No hacemos nada con CO_CARTERA, ya que en el save no se asinga valor.

        // No hacemos nada con PR_IPD_LOG, ya que se trata de un log.

        luceneIncidenceBusiness.deleteDocument(dto.getIncidencia().getId());

        LogCCDTO log = LogCCBusiness.getIncidenciasPasosASLogCCBusiness(dto);
        log.setClass(IncidenciasPasosSPBusiness.class);
        log.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logCCBusiness.create(log);
    }

    @Override
    protected void afterFind(List<IncidenciasPasosSPDTO> list, IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);
        loadExtraData(list, 0, 101);
    }

    @Override
    public void loadExtraData(List<IncidenciasPasosSPDTO> list, int ini, int max) throws BusinessException {
        Map<Long, ClienteCCDTO> cacheCliente = new HashMap<>();
        Map<Long, AbonadosCCDTO> cacheAbonado = new HashMap<>();
        if (list != null && !list.isEmpty()) {
            try {
                IncidenciasPasosSPDTO aux = null;
                List<AsignacionesSPDTO> ntec = null;
                StringBuilder sbuild = null;
                ClienteCCDTO caux = null;
                AbonadosCCDTO baux = null;
                int contador = 0;
                for (IncidenciasPasosSPDTO i : list) {

                    if (contador >= ini && !Boolean.TRUE.equals(i.getActualizado())) {
                        // tecnicos
                        ntec = asignacionesSPBusiness.obtenerAsignacionesIncidencias(
                                AsignacionesSPDTO.builder().codIncidencia(i.getIncidencia().getId()).codSeq(i.getCodSeq()).build());
                        if (ntec != null && !ntec.isEmpty()) {
                            sbuild = new StringBuilder();
                            for (AsignacionesSPDTO ele : ntec) {
                                sbuild.append(", ").append(ele.getName());
                            }
                            i.setTxtAsignaciones(StringUtils.substring(sbuild.toString(), 2));
                            i.setAsignaciones(ntec);
                        }

                        // fecha y usuario
                        aux = getDao().obtenerFechaUsuarioCreacion(i);
                        if (aux != null) {
                            i.setFecCreacion(aux.getFecIntroduccion());
                            i.setUsuCreacion(aux.getUsuario());
                        }

                        // obtener cliente.
                        if (i.getIncidencia().getCliente() != null && i.getIncidencia().getCliente().getId() != null) {
                            caux = cacheCliente.get(i.getIncidencia().getCliente().getId());
                            if (caux == null) {
                                caux = getDao().obtenerCliente(i);
                                if (caux != null) {
                                    cacheCliente.put(caux.getId(), caux);
                                }
                            }
                            i.getIncidencia().setCliente(caux);
                            if (caux != null && caux.getDireccion() != null) {
                                i.setTxtLocalidadCliente(caux.getDireccion().getLocalidad().getName());
                            }
                        }

                        // obtener abonados
                        if (i.getIncidencia().getAbonado() != null && i.getIncidencia().getAbonado().getId() != null) {
                            baux = cacheAbonado.get(i.getIncidencia().getAbonado().getId());
                            if (baux == null) {
                                baux = getDao().obtenerAbonado(i);
                                if (baux != null) {
                                    cacheAbonado.put(baux.getId(), baux);
                                }
                            }
                            i.getIncidencia().setAbonado(baux);
                            if (baux != null && baux.getDireccion() != null)
                                i.setTxtLocalidadAbonado(i.getIncidencia().getAbonado().getDireccion().getLocalidad().getName());
                        }

                        try {
                            IncidenciasPasosSPDTO iWtext = getDao().getHeavyTextField(i);
                            if (iWtext != null) {
                                i.setTxtDescripcion(iWtext.getTxtDescripcion());
                                i.setTxtAccion(iWtext.getTxtAccion());
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }

                        IncidenciasAtributosSPDTO filtroAtributos = new IncidenciasAtributosSPDTO();
                        filtroAtributos.setIncidencia(new IncidenciasSPDTO(i.getIncidencia().getId()));
                        i.setAtributos(incidenciasAtributosSPBusiness.find(filtroAtributos));

                        i.setActualizado(Boolean.TRUE);
                    }

                    if (++contador > (ini + max)) {
                        break;
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    public Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getFecIntroduccion() == null || dto.getIncidencia() == null || dto.getIncidencia().getCliente() == null
                || dto.getIncidencia().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }

        try {
            return getDao().incidenciasAbiertasImpagados(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Date maxFecIntroduccion() throws RuleException, BusinessException, ApiException {
        try {
            return getDao().maxFecIntroduccion();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Date minFecIntroduccion() throws RuleException, BusinessException, ApiException {
        try {
            return getDao().minFecIntroduccion();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<IncidenciasPasosSPDTO> searchTech(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_TEC_INCIDENCIAS_SEARCH);
        // null o 1
        if (param == null || StringUtils.isBlank(param.getValor()) || "1".equalsIgnoreCase(param.getValor())) {
            GosUserDTO user = contextApp.getUser();
            List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness.find(new AsignacionesUsuariosSPDTO(null, user.getUsername()));
            if (asigusu != null && !asigusu.isEmpty()) {
                dto.setAsignaciones(new ArrayList<>());
                for (AsignacionesUsuariosSPDTO asignacion : asigusu) {
                    dto.getAsignaciones().add(asignacion.getAsignacion());
                }
            }
        } else {
            // 2 por codigo responsable+
            if ("2".equalsIgnoreCase(param.getValor())) {
                GosUserDTO user = contextApp.getUser();
                List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness
                        .find(new AsignacionesUsuariosSPDTO(null, user.getUsername()));
                if (asigusu != null && !asigusu.isEmpty()) {
                    dto.setAsignaciones(new ArrayList<>());
                    AsignacionesSPDTO responsable = null;
                    List<AsignacionesSPDTO> listResponsable = null;
                    for (AsignacionesUsuariosSPDTO asignacion : asigusu) {
                        dto.getAsignaciones().add(asignacion.getAsignacion());
                        responsable = new AsignacionesSPDTO();
                        responsable.setManager(asignacion.getAsignacion());
                        listResponsable = asignacionesSPBusiness.find(responsable);
                        if (listResponsable != null && !listResponsable.isEmpty()) {
                            dto.getAsignaciones().addAll(listResponsable);
                        }
                    }
                }
            }

        }
        // 3 sin filtrar

        // Si buscamos por id pasmos de los filtros.
        if (dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            filtro.setIncidencia(new IncidenciasSPDTO());
            filtro.getIncidencia().setId(dto.getIncidencia().getId());

            List<IncidenciasPasosSPDTO> listIncidencia = find(filtro);

            if (listIncidencia == null || listIncidencia.isEmpty()) {
                filtro = new IncidenciasPasosSPDTO();
                filtro.setIncidencia(new IncidenciasSPDTO());
                filtro.getIncidencia().setCliente(new ClienteCCDTO(dto.getIncidencia().getId()));
                listIncidencia = find(filtro);
            }

            return listIncidencia;
        } else {

            return find(dto);
        }

    }

    @Override
    public void firmarIncidencia(GestionDocumentalCCDTO gestionDocumental) throws RuleException, BusinessException, ApiException {
        if (gestionDocumental == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (gestionDocumental.getBinFichero() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "binFichero");

        if (gestionDocumental.getCodIncidencia() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "codIncidencia");

        byte[] file = generarParteConFirma(gestionDocumental.getCodIncidencia(), gestionDocumental.getBinFichero());

        if (file == null || file.length == 0)
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL);

        GestionDocumentalCCDTO item = new GestionDocumentalCCDTO();
        item.setCodCliente(0l);
        item.setCodIncidencia(gestionDocumental.getCodIncidencia());
        item.setBinFichero(file);
        item.setFecFichero(new Date());
        item.setName(StringUtils.isBlank(gestionDocumental.getName())
                ? ("PTF" + (new SimpleDateFormat(Constantes.DateFormat.ISO_DATE_COMPACT).format(item.getFecFichero())) + ".PDF")
                : gestionDocumental.getName());
        item.setTipo(Constantes.ContentType.APPLICATION_PDF);

        gestionDocumentalCCBusiness.create(item);
    }

    @Override
    public void envioInformeNotificacion(IncidenciasPasosSPDTO dto)
            throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getTipo() == null || dto.getTipo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "tipo.id");

        if (dto.getTrabajo() == null || dto.getTrabajo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "trabajo.id");

        if (dto.getEstado() == null || dto.getEstado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "estado.id");

        if (dto.getIncidencia() == null || dto.getIncidencia().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.id");

        if (dto.getIncidencia().getCliente() == null || dto.getIncidencia().getCliente().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.cliente.id");

        if (StringUtils.isBlank(dto.getIncidencia().getCliente().getName()))
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.cliente.name");

        if (StringUtils.isBlank(dto.getIncidencia().getCliente().getTxtEmail()))
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.cliente.txtEmail");

        if (dto.getIncidencia().getFactura() == null || dto.getIncidencia().getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.factura.id");

        if (dto.getIncidencia().getFactura().getFecEmision() == null)
            throw new ApiException(ClassIdEnum.CLASS_INCIDENCIAS_PASOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, "incidencia.factura.fecEmision");

        ParamGSDTO param = null;

        SimpleDateFormat ffecha = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
        SimpleDateFormat fmesanio = new SimpleDateFormat(Constantes.DateFormat.MONTH_YEAR);
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(new Date());
        gc.add(Calendar.DAY_OF_YEAR, 15);
        MailDTO mdto = new MailDTO();

        NotificacionesSPDTO notif = new NotificacionesSPDTO();
        notif.setTipo(new TiposSPDTO(dto.getTipo().getId()));
        notif.setTrabajo(new TrabajosSPDTO(dto.getTrabajo().getId()));
        notif.setEstado(new EstadosSPDTO(dto.getEstado().getId()));
        notif = notificacionesSPBusiness.obtenerNotificacion(notif);

        Objects.requireNonNull(notif, "notif");

        Locale locale = getClienteCCBusiness().findLocale(dto.getIncidencia().getCliente());

        String localeStr = locale == null ? "" : "_" + locale.toString();

        Map<String, String> map = new HashMap<>();

        if (!StringUtils.isBlank(notif.getAsunto())) {
            mdto.setSubject(notif.getAsunto());
        } else {
            param = paramGSBusiness.obtenerParametro(
                    FinalParamGSEnum.IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO.getKey() + String.valueOf(notif.getTrabajo().getId()) + localeStr);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                mdto.setSubject(param.getValor());
            else
                mdto.setSubject("Impago");
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(notif.getTrabajo().getId()));

        if (param == null || StringUtils.isBlank(param.getValor()))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X,
                    FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(notif.getTrabajo().getId())));

        mdto.setTemplate(new FileDTO(StringUtils.replace(param.getValor(), ".vm", localeStr + ".vm")));

        mdto.setMails(new ArrayList<>());

        for (String mail : UtilsEnum.instance.tokenizer(dto.getIncidencia().getCliente().getTxtEmail())) {
            if (EmailValidator.instance.validarMail(mail))
                mdto.getMails().add(mail);
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_ECERTIFICADO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            mdto.setBccmails(new ArrayList<>());

            for (String mail : UtilsEnum.instance.tokenizer(param.getValor())) {
                if (EmailValidator.instance.validarMail(mail))
                    mdto.getBccmails().add(mail);
            }
        }

        map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_SUBJECT, mdto.getSubject());
        map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_MES_ANIO, fmesanio.format(dto.getIncidencia().getFactura().getFecEmision()));
        map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_FECHA_PAGO, ffecha.format(gc.getTime())); // fec vencimiento

        CarteraCODTO co = new CarteraCODTO();
        co.setCodCliente(dto.getIncidencia().getCliente().getId());
        map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_DEUDA_ACUMULADA, UtilsEnum.instance
                .decimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES, getCarteraCOBusiness().obtenerImporteClienteCartera(co)));

        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodIncidencia(dto.getIncidencia().getId());
        List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
        if (valorDeuda != null && !valorDeuda.isEmpty()) {
            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_DEUDA_DEVUELTA,
                    UtilsEnum.instance.decimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES, valorDeuda.get(0)));
        }

        map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_NOMBRE_CLIENTE, dto.getIncidencia().getCliente().getName());

        FileDTO attach = null;
        attach = new FileDTO();

        param = paramGSBusiness
                .obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey() + String.valueOf(notif.getTrabajo().getId()) + localeStr);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            attach.setName(param.getValor());
        } else {
            attach.setName("Notificacion.pdf");
        }

        attach.setData(generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId()));

        mdto.setParamsTemplate(map);

        if (attach != null) {
            mdto.setAttachements(Collections.singletonList(attach));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FROM);

        if (param != null && !StringUtils.isBlank(param.getValor()) && EmailValidator.instance.validarMail(param.getValor())) {
            mdto.setFrom(param.getValor());
        }

        mailBusiness.configFromCliente(dto.getIncidencia().getCliente().getId());
        mailBusiness.sendMail(mdto);
    }

    private IClienteCCBusiness getClienteCCBusiness() {
        if (cicloClienteCCBusiness == null) {
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

            Objects.requireNonNull(webApplicationContext, "webApplicationContext");

            cicloClienteCCBusiness = webApplicationContext.getBean(IClienteCCBusiness.class);
        }

        return cicloClienteCCBusiness;
    }

    private ICarteraCOBusiness getCarteraCOBusiness() {
        if (cicloCarteraCOBusiness == null) {
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

            Objects.requireNonNull(webApplicationContext, "webApplicationContext");

            cicloCarteraCOBusiness = webApplicationContext.getBean(ICarteraCOBusiness.class);
        }

        return cicloCarteraCOBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    public void setIncidenciasAsignacionesSPBusiness(IIncidenciasAsignacionesSPBusiness incidenciasAsignacionesSPBusiness) {
        this.incidenciasAsignacionesSPBusiness = incidenciasAsignacionesSPBusiness;
    }

    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setIncidenciasAtributosSPBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        this.incidenciasAtributosSPBusiness = incidenciasAtributosSPBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public void setSubIncidenciaSPBusiness(ISubIncidenciaSPBusiness subIncidenciaSPBusiness) {
        this.subIncidenciaSPBusiness = subIncidenciaSPBusiness;
    }

    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setLuceneIncidenceBusiness(ILuceneIncidenceBusiness luceneIncidenceBusiness) {
        this.luceneIncidenceBusiness = luceneIncidenceBusiness;
    }

    public void setIncidenciasFirmasSPBusiness(IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness) {
        this.incidenciasFirmasSPBusiness = incidenciasFirmasSPBusiness;
    }

    public void setPdaRertornoSPBusiness(IPDARertornoSPBusiness pdaRertornoSPBusiness) {
        this.pdaRertornoSPBusiness = pdaRertornoSPBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setAsignacionesUsuariosSPBusiness(IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness) {
        this.asignacionesUsuariosSPBusiness = asignacionesUsuariosSPBusiness;
    }

    public void setGoogleCalendarFacade(IGoogleCalendarFacade googleCalendarFacade) {
        this.googleCalendarFacade = googleCalendarFacade;
    }

}
