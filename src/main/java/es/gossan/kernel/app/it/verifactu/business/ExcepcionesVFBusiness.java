package es.gossan.kernel.app.it.verifactu.business;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.helpers.network.NetworkUtils;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.it.verifactu.mapper.ExcepcionesVFMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ExcepcionesVFBusiness extends AdapterBasicBusiness<ExcepcionVFDTO, ExcepcionVFCriteriaDTO, ExcepcionesVFMapper>
        implements IExcepcionesVFBusiness {

    private static final long serialVersionUID = 6130004863332792178L;

    private static final Logger logger = LoggerFactory.getLogger(ExcepcionesVFBusiness.class);

    private static final String ENVIRONMENT_VARIABLE_RA_ALIAS_MAQUINA = "RA_ALIAS_MAQUINA";
    private static final Integer NUMERO_OCURRENCIAS = 10;
    private static final Integer PLAZO_DIAS_REENVIO_NOTIFICACION = -7;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: Serie %s bloqueada por existir incidencias con VeriFactu
         */
        ERROR_1001("1001", FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_MESSAGE_SERIE_BLOQUEADA), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

    }

    private INumSerieBIBusiness numSerieBIBusiness;
    private transient ISettingsVFBusiness settingsVFBusiness;
    private IRegistrosVFBusiness registrosVFBusiness;
    private IModosTrabajoVFBusiness modosTrabajoVFBusiness;
    private transient IMailBusiness mailBusiness;

    private static final FSync<Long, ExcepcionVFDTO, ExcepcionVFDTO> updateSync = new FSync<>();
    private SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public ExcepcionVFDTO modify(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002, "id");

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return updateSync.execute(dto.getId(), dto, dtoSync -> super.modify(dtoSync, findById(dtoSync)));
    }

    @Override
    protected void beforeModify(ExcepcionVFDTO dto, ExcepcionVFDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        dto.setFecha(oldDto.getFecha());
        dto.setComunicacion(oldDto.getComunicacion());
        dto.setEvento(oldDto.getEvento());
        dto.setRegistro(oldDto.getRegistro());
        dto.setDescripcion(oldDto.getDescripcion());
        dto.setDetalle(oldDto.getDetalle());
        dto.setTipo(oldDto.getTipo());
        dto.setNotificarSoporte(oldDto.getNotificarSoporte());

        verify(dto);
    }

    @Override
    public void delete(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    protected void beforeCreate(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setFecha(new Date());
        dto.setResuelta(false);

        if (dto.getNotificarSoporte() == null)
            dto.setNotificarSoporte(false);

        if (dto.getNumeroOcurrencias() == null)
            dto.setNumeroOcurrencias(1);

        verify(dto);

        // Todas las excepciones se registran también en el log.
        if (logger.isErrorEnabled())
            logger.error(dto.toString());
    }

    private void verify(ExcepcionVFDTO dto) throws RuleException, BusinessException {
        if (dto.getEmpresa() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_EMPRESA);

        if (dto.getFecha() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_FECHA);

        int count = 0;

        if (dto.getComunicacion() != null && dto.getComunicacion().getId() != null)
            count++;

        if (dto.getRegistro() != null && dto.getRegistro().getId() != null)
            count++;

        if (dto.getEvento() != null && dto.getEvento().getId() != null)
            count++;

        if (count > 1)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.SOLO_ES_POSIBLE_ESTABLECER_UNO_DE_LOS_SIGUIENTES_CAMPOS_AL_MISMO_TIEMPO,
                            "comunicacion, registro o evento"));

        if (StringUtils.isBlank(dto.getDescripcion()))
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_DESCRIPCION, dto.getDescripcion().length(),
                    ExcepcionVFDTO.DESCRIPCION_SIZE);

        if (dto.getResuelta() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_RESUELTA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_TIPO);

        if (dto.getNumeroOcurrencias() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_NUMERO_OCURRENCIAS);
    }

    @Override
    public void persistir(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        verifyPersistirResolver(dto);

        List<ExcepcionVFDTO> listExcepcion = findPersistirResolver(dto);

        if (listExcepcion.isEmpty())
            create(dto);
        else if (listExcepcion.size() == 1) {
            dto = listExcepcion.get(0);
            dto.setNumeroOcurrencias(dto.getNumeroOcurrencias() + 1);
            modify(dto);
        } else
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Existen %s notificaciones del tipo %s para la empresa %s",
                    listExcepcion.size(), dto.getTipo().name(), dto.getEmpresa()));
    }

    @Override
    public void rosolver(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        verifyPersistirResolver(dto);

        List<ExcepcionVFDTO> listExcepcion = findPersistirResolver(dto);

        if (listExcepcion.isEmpty()) {
            // No hacemos nada
        } else if (listExcepcion.size() == 1) {
            dto = listExcepcion.get(0);
            dto.setResuelta(true);
            modify(dto);
        } else
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Existen %s notificaciones del tipo %s para la empresa %s",
                    listExcepcion.size(), dto.getTipo().name(), dto.getEmpresa()));
    }

    private void verifyPersistirResolver(ExcepcionVFDTO dto) throws RuleException, BusinessException {
        if (dto.getEmpresa() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_EMPRESA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_TIPO);

        int count = 0;

        if (dto.getComunicacion() != null && dto.getComunicacion().getId() != null)
            count++;

        if (dto.getRegistro() != null && dto.getRegistro().getId() != null)
            count++;

        if (dto.getEvento() != null && dto.getEvento().getId() != null)
            count++;

        if (count > 1)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.SOLO_ES_POSIBLE_ESTABLECER_UNO_DE_LOS_SIGUIENTES_CAMPOS_AL_MISMO_TIEMPO,
                            "comunicacion, registro o evento"));
    }

    private List<ExcepcionVFDTO> findPersistirResolver(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        ExcepcionVFCriteriaDTO excepcionFilter = new ExcepcionVFCriteriaDTO();

        excepcionFilter.setEmpresa(dto.getEmpresa());
        excepcionFilter.setTipo(dto.getTipo());
        excepcionFilter.setComunicacion(dto.getComunicacion());
        excepcionFilter.setRegistro(dto.getRegistro());
        excepcionFilter.setEvento(dto.getEvento());
        excepcionFilter.setResuelta(false);

        return find(excepcionFilter);
    }

    /**
     * @throws RuleException
     *             Si la serie está bloquedada y el parámetro <code>throwException</code> es true.
     */
    @Override
    public boolean serieBloqueada(NumSerieBIDTO numSerie, boolean throwException) throws BusinessException, RuleException, ApiException {
        List<NumSerieBIDTO> listSeriesBloqueadas = new ArrayList<>();

        // Las excepciones de tipo CERTIFICADO no permiten el paso a cobros.
        ExcepcionVFCriteriaDTO excepcionFilter = new ExcepcionVFCriteriaDTO();

        excepcionFilter.setResuelta(false);
        excepcionFilter.setTipo(ExcepcionVFTipoEnum.CERTIFICADO);

        List<ExcepcionVFDTO> listExcepcionCertificado = find(excepcionFilter);

        if (listExcepcionCertificado != null && !listExcepcionCertificado.isEmpty()) {
            List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.findAll(null);

            listSeriesBloqueadas.addAll(listNumSerie.stream()
                    .filter(numSerieLoop -> listExcepcionCertificado.stream()
                            .filter(excepcionLoop -> excepcionLoop.getEmpresa().getId().equals(numSerieLoop.getEmpresa().getId())).count() > 0)
                    .toList());
        }

        boolean serieBloqueada = listSeriesBloqueadas.stream().anyMatch(numSerieLoop -> numSerieLoop.getId().equals(numSerie.getId()));

        if (serieBloqueada && throwException)
            throw new RuleException(ClassIdEnum.CLASS_0037, ClassErrorEnum.ERROR_1001, StringUtils.defaultString(numSerie.getName()));

        return serieBloqueada;
    }

    @Override
    public void notificarExcepciones(List<ExcepcionVFTipoEnum> tipos) throws BusinessException {
        try {
            ExcepcionVFCriteriaDTO filter = new ExcepcionVFCriteriaDTO();
            filter.setResuelta(false);
            filter.setNotificarSoporte(true);
            filter.setTipos(tipos);

            List<ExcepcionVFDTO> lista = filtrarExcepcionesParaNotificar(find(filter));

            if (lista == null || lista.isEmpty()) {
                logger.info("No hay excepciones para notificar.");
                return;
            }

            logger.info("Se han encontrado {} excepciones para notificar.", lista.size());

            envioEmail(lista);

            for (ExcepcionVFDTO e : lista) {
                e.setUltimaNotificacion(new Date());
                modify(e);
            }
            logger.info("Excepciones actualizadas.");

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private List<ExcepcionVFDTO> filtrarExcepcionesParaNotificar(List<ExcepcionVFDTO> listaOriginal) {
        if (listaOriginal == null)
            return Collections.emptyList();

        return listaOriginal.stream() //
                .filter(e -> e.getTipo() != ExcepcionVFTipoEnum.CONEXION
                        || (e.getNumeroOcurrencias() != null && e.getNumeroOcurrencias() >= NUMERO_OCURRENCIAS)) //
                .filter(e -> checkFechaUltimaNotificacion(e.getUltimaNotificacion())).toList();
    }

    private static boolean checkFechaUltimaNotificacion(Date ultimaNotificacion) {
        if (ultimaNotificacion == null) {
            return true;
        }

        Calendar fechaPlazoReenvioNotificacion = Calendar.getInstance();
        fechaPlazoReenvioNotificacion.add(Calendar.DAY_OF_YEAR, PLAZO_DIAS_REENVIO_NOTIFICACION);

        return ultimaNotificacion.before(fechaPlazoReenvioNotificacion.getTime());
    }

    public void envioEmail(List<ExcepcionVFDTO> lista)
            throws RuleException, BusinessException, ApiException, BusinessMailException, ApiMailException {
        mailBusiness.configFromSystem();
        MailDTO mailConfig = prepararEnvioEmail(lista);
        mailBusiness.sendMail(mailConfig);
        logger.info("Correo enviado");
    }

    private MailDTO prepararEnvioEmail(List<ExcepcionVFDTO> lista) throws RuleException, BusinessException, ApiException {

        Map<String, Object> data = new HashMap<>();
        List<Map<String, String>> values = new ArrayList<>();

        setInfoSistema(values);

        setInfoExcepciones(lista, values);

        data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_TITLE,
                "Notificación de Excepciones Verifactu a Soporte - " + sdf.format(new Date()));
        data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_VALUES, values);

        MailDTO mailConfig = new MailDTO();
        mailConfig.setSubject("Notificación de Excepciones Verifactu a Soporte");
        SettingVFDTO setting = settingsVFBusiness.recuperar();
        mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(setting.getMailNotificacionExcepciones())));
        mailConfig.setTemplate(new FileDTO(Constantes.Mail.Templates.NotificacionGenerico.FILE));
        mailConfig.setParamsTemplate(data);
        return mailConfig;
    }

    private void setInfoSistema(List<Map<String, String>> values) {
        InetAddress inetAddress = null;
        Map<String, String> value = new LinkedHashMap<>();

        try {
            inetAddress = InetAddress.getLocalHost();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }

        if (inetAddress != null) {
            value.put("HostName", inetAddress.getHostName());
            value.put("IP", NetworkUtils.getIpAddresses().toString());
        }

        String aliasMaquita = System.getenv(ENVIRONMENT_VARIABLE_RA_ALIAS_MAQUINA);
        if (StringUtils.isNotBlank(aliasMaquita))
            value.put("Alias máquina", System.getenv(ENVIRONMENT_VARIABLE_RA_ALIAS_MAQUINA));

        if (!value.isEmpty())
            values.add(value);
    }

    private void setInfoExcepciones(List<ExcepcionVFDTO> lista, List<Map<String, String>> values) {

        for (ExcepcionVFDTO ex : lista) {
            Map<String, String> value = new LinkedHashMap<>();
            value.put("Id", String.valueOf(ex.getId()));
            value.put("Fecha", sdf.format(ex.getFecha()));
            value.put("Id empresa", ex.getEmpresa().getId().toString());
            value.put("Tipo", ex.getTipo().name());
            value.put("Descripción", ex.getDescripcion());

            if (ex.getComunicacion() != null && ex.getComunicacion().getId() != null)
                value.put("Id comunicación", ex.getComunicacion().getId().toString());

            if (ex.getEvento() != null && ex.getEvento().getId() != null)
                value.put("Id evento", ex.getEvento().getId().toString());

            if (ex.getRegistro() != null && ex.getRegistro().getId() != null)
                value.put("Id registro", ex.getRegistro().getId().toString());

            value.put("Número de ocurrencias", String.valueOf(ex.getNumeroOcurrencias().toString()));
            value.put("Última notificación", ex.getUltimaNotificacion() != null ? sdf.format(ex.getUltimaNotificacion()) : "Nunca");
            values.add(value);
        }
    }

    @Override
    public void marcarComoResuelta(ExcepcionVFDTO excepcion) throws BusinessException {
        try {
            excepcion.setResuelta(Boolean.TRUE);
            modify(excepcion);

            if (excepcion.getTipo().equals(ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA)) {
                RegistroVFCriteriaDTO registroCriteria = new RegistroVFCriteriaDTO();
                registroCriteria.setComunicacion(excepcion.getComunicacion());
                List<RegistroVFDTO> listRegistros = registrosVFBusiness.find(registroCriteria);

                for (RegistroVFDTO registro : listRegistros) {

                    RegistroVFDTO registroExcepcion = new RegistroVFDTO();
                    registroExcepcion.setId(registro.getId());
                    ExcepcionVFCriteriaDTO excepcionCriteria = new ExcepcionVFCriteriaDTO();
                    excepcionCriteria.setResuelta(Boolean.FALSE);
                    excepcionCriteria.setRegistro(registroExcepcion);
                    List<ExcepcionVFDTO> listExcepciones = find(excepcionCriteria);

                    if (listExcepciones.isEmpty()) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                "No se encontró excepción para el registro con ID: " + registro.getId());
                    }

                    if (listExcepciones.size() > 1) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                "Se encontró más de una excepción para el registro con ID: " + registro.getId());
                    }

                    ExcepcionVFDTO excepcionRegistro = listExcepciones.get(0);
                    excepcionRegistro.setResuelta(Boolean.TRUE);
                    modify(excepcionRegistro);
                }
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void reenviarFacturas(ExcepcionVFDTO excepcion) throws BusinessException {
        try {

            if (findById(excepcion) == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se encontró excepción con ID: " + excepcion.getId());
            }

            if (excepcion.getTipo().equals(ExcepcionVFTipoEnum.REGISTRO_INCORRECTO)) {
                RegistroVFCriteriaDTO registroCriteria = new RegistroVFCriteriaDTO();
                registroCriteria.setComunicacion(excepcion.getComunicacion());
                RegistroVFDTO registro = registrosVFBusiness.findById(registroCriteria);

                reenviarFacturaRegistro(registro);
            }

            if (excepcion.getTipo().equals(ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA)) {
                RegistroVFCriteriaDTO registroCriteria = new RegistroVFCriteriaDTO();
                registroCriteria.setComunicacion(excepcion.getComunicacion());
                List<RegistroVFDTO> listRegistros = registrosVFBusiness.find(registroCriteria);

                if (listRegistros.isEmpty()) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            "No se encontraron registros asociados a la comunicación: " + excepcion.getComunicacion().getId());
                }

                for (RegistroVFDTO registro : listRegistros) {
                    reenviarFacturaRegistro(registro);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void reenviarFacturaRegistro(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        if (registro.getEstado().equals(RegistroVFEstadoEnum.INCORRECTO) || registro.getEstado().equals(RegistroVFEstadoEnum.ACEPTADO_CON_ERRORES)) {

            // No es posible realizar la inyección con Spring ya que se produce una referencia circular
            IFacturaBIBusiness facturaBIBusiness = ContextLoader.getCurrentWebApplicationContext().getBean("facturaBIBusiness",
                    IFacturaBIBusiness.class);
            FacturaBIDTO factura = facturaBIBusiness.findById(registro.getFactura());

            ModoTrabajoVFEnum modoTrabajo = modosTrabajoVFBusiness.modoTrabajoParaFecha(factura.getFecEmision());

            if (modoTrabajo == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, modoTrabajo, ModoTrabajoVFEnum.class));

            switch (modoTrabajo) {
                case NO_VERIFACTU:
                    factura.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR);
                    facturaBIBusiness.actualizarVerifactuRegistroEstado(factura);
                    break;
                case VERIFACTU:
                    factura.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                    facturaBIBusiness.actualizarVerifactuRemisionEstado(factura);
                    break;
                default:
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, modoTrabajo, ModoTrabajoVFEnum.class));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El registro con ID: " + registro.getId() + " no tiene estado INCORRECTO o ACEPTADO CON ERRORES");
        }
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public void setSettingsVFBusiness(ISettingsVFBusiness settingsVFBusiness) {
        this.settingsVFBusiness = settingsVFBusiness;
    }

    public void setRegistrosVFBusiness(IRegistrosVFBusiness registrosVFBusiness) {
        this.registrosVFBusiness = registrosVFBusiness;
    }

    public void setModosTrabajoVFBusiness(IModosTrabajoVFBusiness modosTrabajoVFBusiness) {
        this.modosTrabajoVFBusiness = modosTrabajoVFBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }
}
