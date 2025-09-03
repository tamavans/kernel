package es.gossan.kernel.core.mail.business;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.sql.DataSource;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.ProcesoImpresionConfig;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaConceptoBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.it.gosresources.GosResourcesConn;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.mail.business.personalize.IPersonalizeFacturaMailBusiness;
import es.gossan.kernel.core.mail.business.personalize.PersonalizeFacturaMailBusinessDefecto;
import es.gossan.kernel.core.mail.business.personalize.PersonalizeFacturaMailBusinessEstabanell;
import es.gossan.kernel.core.mail.dto.FacturaMailLogDTO;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.ConfigMailDTO;
import es.gossan.kernel.system.communication.mail.business.IConfigMailBusiness;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaMailBusiness implements IFacturaMailBusiness {

    private static final Logger logger = LoggerFactory.getLogger(FacturaMailBusiness.class);

    private static final String MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML = "Falta columna %s en consulta XML.";
    private static final String COLUMN_NUM_FACTURA = "NUM_FACTURA";
    private static final String COLUMN_COD_CLIENTE = "COD_CLIENTE";
    private static final String COLUMN_TXT_EMAIL = "TXT_EMAIL";
    private static final String COLUMN_NUM_FACTINTERNO = "NUM_FACTINTERNO";
    private static final String COLUMN_FEC_EMISION = "FEC_EMISION";
    private static final String SEPARADOR = "--------------------------------------------------------------------------------------------------------------------------------------------------------------";
    private static final String FORMATO_MM_YY = "MM-yy";
    private static final String KEY_APPLICATION_LOG = "log";
    private static final String KEY_APPLICATION_PERCENTAGE_SENT = "percentageSent";
    private static final String KEY_APPLICATION_STOP_SHIPPING = "stopShipping";
    private static final String KEY_APPLICATION_SENDING = "sending";
    private static final int MAX_ROW_LOG = 500;

    private IMailBusiness mailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private GosResourcesConn gosResourcesConn;
    @Qualifier("txManager")
    private DataSourceTransactionManager dsManager;
    private IConfigMailBusiness configMailBusiness;
    private IContextApp contextApp;
    private IUtilsMessages utilsMessages;

    @Nullable
    private ConfigMailDTO configMail;

    // Parámetros GS_PARAM
    private String empresa;
    private String adobeLogo;
    @Nullable
    private String nombreFactura;
    private String template;
    private boolean ponerFechaNombreFactura;
    private boolean ponerNumFacturaNombreFactura;
    @Nullable
    private Long delay;
    private String formatoFechaEnvioFacturaEmail;
    @Nullable
    private String procesoImpresionParametrosCliente;

    // Parámetros constructor
    private OrigenPeticionEnum origenPeticion;
    @Nullable
    private String emailNotificacion;
    private String xmlProfesoImpresion;

    // Logs
    @Nullable
    private String fileLog;
    @Nullable
    private String username;
    @Nullable
    private String connectionProfileName;
    private String tokenInfo = "";
    @Nullable
    private FileWriter fileWriterLog;
    @Nullable
    private PrintWriter printWriterLog;

    // Control multiple ejecución envío masivo
    private String applicationMapPreKey;

    private boolean envioMasivo;

    public void init() {
        applicationMapPreKey = FacturaMailBusiness.class.getName() + "."; // Si queremos que puede estar en ejecución más de un envío masivo al mismo
                                                                          // tiempo le podemos contatenar el usuario
                                                                          // JSFUtils.instance.getUser().getConnectionProfile() + "."

        synchronized (FacturaMailBusiness.class) {
            if (contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_SENDING) == null) {
                contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
            }
        }
    }

    @Override
    public void sendMail(OrigenPeticionEnum origenPeticion, FacturaBIDTO factura)
            throws BusinessException, RuleException, ApiException, ApiMailException, BusinessMailException {
        sendMail(origenPeticion, factura, null);
    }

    @Override
    public void sendMail(OrigenPeticionEnum origenPeticion, FacturaBIDTO factura, String emailNotificacion)
            throws BusinessException, RuleException, ApiException, ApiMailException, BusinessMailException {

        if (factura.getIndPacobros() == 0) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_NO));
        }

        try {
            if (origenPeticion == null)
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "origenPeticion");

            if (factura.getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.id");

            if (StringUtils.isBlank(factura.getMail()))
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.mail");

            this.origenPeticion = origenPeticion;
            this.emailNotificacion = emailNotificacion;

            envioMasivo = false;

            configMail = null;

            config(null);

            sendFacturas(Arrays.asList(getFactura(factura.getId(), factura.getMail())));
        } catch (ParserConfigurationException | IOException | SAXException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } finally {
            sendingSignal();
        }
    }

    @Override
    public void sendMail(OrigenPeticionEnum origenPeticion, //
            String xmlProfesoImpresion, //
            Long codPeriodo, //
            Long codImpresion, //
            @Nullable Long codFormaPago, //
            @Nullable String fileNameFactura, //
            @Nullable String emailNotificacion) throws BusinessException, RuleException, ApiException, ApiMailException, BusinessMailException {

        try {
            if (origenPeticion == null)
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "origenPeticion");

            if (StringUtils.isBlank(xmlProfesoImpresion))
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "xmlProfesoImpresion");

            if (!new File(xmlProfesoImpresion).exists())
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0004, "xmlProfesoImpresion", xmlProfesoImpresion);

            if (codPeriodo == null)
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "codPeriodo");

            if (codImpresion == null)
                throw new ApiException(ClassIdEnum.CLASS_FACTURA_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002, "codImpresion");

            if (!sendingWait())
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IMPRESION_PROCESO_EN_EJECUCION));

            this.origenPeticion = origenPeticion;
            this.xmlProfesoImpresion = xmlProfesoImpresion;
            this.emailNotificacion = emailNotificacion;

            envioMasivo = true;

            PIConfigDTO piConfig = ProcesoImpresionConfig.parser.obtenerDatos(xmlProfesoImpresion);

            configMail = configMailBusiness.fromProcesoImpresion(piConfig);

            config(fileNameFactura);

            sendFacturas(getListFacturas(piConfig.getQuery(), codPeriodo, codImpresion, codFormaPago));
        } catch (ParserConfigurationException | IOException | SAXException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } finally {
            sendingSignal();
        }
    }

    private void configFileLog() {
        try {
            fileLog = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOG_ENVIO_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                File f = new File(param.getValor());
                if (f.exists() && f.canWrite()) {
                    username = contextApp.getUser().getUsername();
                    connectionProfileName = contextApp.getUser().getConnectionProfile().name();

                    if (envioMasivo) {
                        fileLog = param.getValor();
                        fileLog += new SimpleDateFormat("yyyyMMdd_hhmm").format(new Date());
                        fileLog += "_" + username;
                    } else {
                        fileLog = param.getValor() + "envio_manual";
                        fileLog += "_" + username;
                        tokenInfo = " - Usuario: [" + username + "] Esquema: [" + connectionProfileName + "] Hora: ["
                                + new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME).format(new Date()) + "]";
                    }
                }
            }
        } catch (Exception ex) {
            fileLog = null;
            logger.error(ex.getMessage(), ex);
        }
    }

    private void sendFacturas(List<FacturaBIDTO> listFactura) throws BusinessException, RuleException, ApiException, ApiMailException,
            BusinessMailException, ParserConfigurationException, IOException, SAXException {
        printLogStart();

        if (listFactura != null) {
            setStopShipping(false);

            setPercentageSent(0f);

            setLog(new ArrayList<>());

            int facturasEnviadas = 0;

            for (FacturaBIDTO facturaLoop : listFactura) {
                if (isStopShipping()) {
                    break;
                }

                sendFactura(facturaLoop);

                setPercentageSent(++facturasEnviadas * 100f / listFactura.size());

                if (envioMasivo && delay != null) {
                    UtilsEnum.instance.sleep(delay);
                }
            }

            printLogEnd();

            sendEmailNotification();
        } else {
            printLogListaVacia();
        }
    }

    private void sendFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException, ApiMailException, BusinessMailException,
            ParserConfigurationException, IOException, SAXException {
        try {
            Locale locale = findLocale(factura.getCodCliente());
            SimpleDateFormat formatParamFechaEmision = new SimpleDateFormat(formatoFechaEnvioFacturaEmail, locale);

            printLongFactura(factura);

            if (!StringUtils.isBlank(factura.getMail())) {

                String fechaEmisionConFormato = formatParamFechaEmision.format(factura.getFecEmision());

                FileDTO adjunto = attachement(configMail, fechaEmisionConFormato, factura.getId(), factura.getNumFactura());

                if (adjunto != null) {

                    IPersonalizeFacturaMailBusiness procesoImpresionFacturaPersonalize = getProcesoImpresionFacturaPersonalize(factura, locale);

                    MailDTO mailDto = new MailDTO();

                    mailDto.setSubject(asunto(configMail, fechaEmisionConFormato, locale));
                    mailDto.setMails(mails(factura.getMail()));
                    mailDto.setTemplate(templateForLocale(template, locale));
                    mailDto.setParamsTemplate(paramsTemplate(procesoImpresionFacturaPersonalize, factura, locale, fechaEmisionConFormato));
                    mailDto.setAttachements(Collections.singletonList(adjunto));
                    mailDto.setInline(inLine(procesoImpresionFacturaPersonalize));

                    if (StringUtils.isNotBlank(xmlProfesoImpresion)) {
                        mailBusiness.configFromProcesoImpresion(xmlProfesoImpresion);
                    } else {
                        mailBusiness.configFromCliente(factura.getCodCliente());
                    }

                    mailBusiness.sendMail(mailDto);

                    facturaBIBusiness.actualizarFechaEnvio(factura);

                    printLogOk(factura);
                } else {
                    printLogErrorObtenerPDF(factura);
                }
            } else {
                printLogEmailVacio(factura);
            }
        } catch (BusinessException | RuleException | ApiException | ApiMailException | BusinessMailException | ParserConfigurationException | IOException
                | SAXException e) {
            printLogError(factura, e);

            if (!envioMasivo)
                throw e;
        }
    }

    private Locale findLocale(Long pCodCliente) throws BusinessException, RuleException, ApiException {
        ParamGSDTO vParam = null;
        String[] vLanguageCountry = null;
        ClienteAtributoCCDTO vClienteAtributo = null;
        List<ClienteAtributoCCDTO> vClienteAtributos = null;

        if (pCodCliente != null) {
            vClienteAtributo = new ClienteAtributoCCDTO();
            vClienteAtributo.setCliente(new ClienteCCDTO(pCodCliente));
            vClienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.Cliente.LOCALE));
            vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

            if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getValue(), "_");
            } else {
                vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                    vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                }
            }
        }

        if (vLanguageCountry != null && vLanguageCountry.length == 2)
            return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
        else
            return new Locale(Constantes.DEFAULT_LOCALE_LANG, Constantes.DEFAULT_LOCALE_COUNTRY);
    }

    private FileDTO templateForLocale(String pTemplate, Locale pLocale) {
        String[] templateNameExtension = null;

        if (Constantes.DEFAULT_LOCALE_LANG.equalsIgnoreCase(pLocale.getLanguage())
                && Constantes.DEFAULT_LOCALE_COUNTRY.equalsIgnoreCase(pLocale.getCountry())) {
            return new FileDTO(pTemplate);
        } else {
            templateNameExtension = pTemplate.split("\\.");

            return new FileDTO(templateNameExtension[0] + "_" + pLocale.getLanguage().toLowerCase() + "_" + pLocale.getCountry().toUpperCase() + "."
                    + templateNameExtension[1]);
        }
    }

    private String nameAttachement(String fechaEmisionConFormato, Long codFactura, String numFactura) {
        String name = nombreFactura;

        if (ponerFechaNombreFactura) {
            if (StringUtils.isNotBlank(name)) {
                if (!StringUtils.endsWith(name, "_"))
                    name += "_";

                name += fechaEmisionConFormato;
            } else {
                name = fechaEmisionConFormato;
            }
        }

        if (ponerNumFacturaNombreFactura && StringUtils.isNotBlank(numFactura)) {
            String numFacturaClean = UtilsEnum.cleanFileName(numFactura);

            if (StringUtils.isNotBlank(name)) {
                if (!StringUtils.endsWith(name, "_"))
                    name += "_";

                name += numFacturaClean;
            } else {
                name = numFacturaClean;
            }
        }

        if (StringUtils.isBlank(name))
            name = codFactura.toString();

        name += ".pdf";

        return name;
    }

    private void configTemplate(@Nullable ConfigMailDTO configMail) throws BusinessException {
        ParamGSDTO param;

        template = null;

        if (!envioMasivo) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                template = param.getValor();
            }
        }

        if (template == null //
                && configMail != null //
                && configMail.getConfig().containsKey(Constantes.Mail.Config.TEMPLATE)) {

            template = configMail.getConfig().get(Constantes.Mail.Config.TEMPLATE);
        }

        if (template == null) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_PROCESO_FACTURAS);
            if (param != null && StringUtils.isBlank(param.getValor())) {
                template = param.getValor();
            }
        }

        if (template == null) {
            template = Constantes.Mail.Templates.EnvioFacturaGenerico.FILE;
        }
    }

    private void configDelay(@Nullable ConfigMailDTO configMail) throws BusinessException {
        delay = null;

        if (configMail != null && configMail.getConfig().containsKey(FinalParamGSEnum.DELAY_MAIL.getKey())) {
            delay = UtilsEnum.instance.parseLongDefault(configMail.getConfig().get(FinalParamGSEnum.DELAY_MAIL.getKey()), null);
        }

        if (delay == null) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                delay = UtilsEnum.instance.parseLongDefault(param.getValor(), null);
            }
        }
    }

    private void configEmpresa(@Nullable ConfigMailDTO configMail) throws BusinessException {
        empresa = null;

        if (configMail != null && configMail.getConfig().containsKey(FinalParamGSEnum.NOMBRE_EMPRESA.getKey())) {
            empresa = configMail.getConfig().get(FinalParamGSEnum.NOMBRE_EMPRESA.getKey());
        }

        if (empresa == null) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
            if (param != null) {
                empresa = param.getValor();
            } else {
                empresa = "";
            }
        }
    }

    private void configAdobeLogo() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ADOBE_LOGO);
        if (param != null) {
            adobeLogo = param.getValor();
        } else {
            adobeLogo = "";
        }
    }

    private void configNombreFactura(String fileNameFactura) throws BusinessException {
        if (StringUtils.isBlank(fileNameFactura)) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_FACTURA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                nombreFactura = param.getValor();
            }
        } else {
            nombreFactura = fileNameFactura;
        }
    }

    private void configPonerFechaNombreFactura() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_FECHA_NOMBRE_FACTURA);
        ponerFechaNombreFactura = (param != null && !StringUtils.isBlank(param.getValor()));
    }

    private void configPonerNumFacturaNombreFactura() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_NUM_FACTURA_NOMBRE_FACTURA);
        ponerNumFacturaNombreFactura = (param != null && !StringUtils.isBlank(param.getValor()));
    }

    private void printLogStart() {
        fileWriterLog = null;
        printWriterLog = null;

        if (fileLog != null) {
            try {
                fileWriterLog = new FileWriter(fileLog, true);
                printWriterLog = new PrintWriter(fileWriterLog);

                if (StringUtils.isBlank(tokenInfo)) {
                    printWriterLog.println("#### Impresion de Facturas ####");
                    printWriterLog.println(SEPARADOR);
                    printWriterLog.println(" ");
                    printWriterLog.println("Usuario: " + username);
                    printWriterLog.println("Esquema: " + connectionProfileName);
                    printWriterLog.println("Hora de Inicio: " + (new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME).format(new Date())));
                    printWriterLog.println("LT: " + System.currentTimeMillis());
                    printWriterLog.println(SEPARADOR);
                    printWriterLog.println(" ");
                }
            } catch (Exception e) {
                fileWriterLog = null;
                printWriterLog = null;

                logger.error(e.getMessage(), e);
            }
        }
    }

    private void printLongFactura(FacturaBIDTO factura) {
        if (printWriterLog != null)
            printWriterLog.print(" Factura [" + (factura.getCodCliente() != null ? " CLI " + factura.getCodCliente() : "")
                    + (StringUtils.isBlank(factura.getNumFactura()) ? " # NF " + factura.getNumFactura() : "") + " # FID " + factura.getId()
                    + " # ML " + factura.getMail() + "]: ");
    }

    private void printLogOk(FacturaBIDTO factura) {
        logger.info("Factura Enviada: {}", factura.getId());

        if (printWriterLog != null)
            printWriterLog.println("OK" + tokenInfo);
    }

    private void printLogErrorObtenerPDF(FacturaBIDTO factura) {
        logger.error("Error al obtener PDF: {}", factura.getId());

        getLog().add(
                new FacturaMailLogDTO(factura.getId(), factura.getNumFactura(), factura.getCodCliente(), factura.getMail(), "Factura no generada."));

        if (printWriterLog != null)
            printWriterLog.println("Error al obtener PDF" + tokenInfo);
    }

    private void printLogEmailVacio(FacturaBIDTO factura) {
        logger.error("Factura con email vacío: {}", factura.getId());

        getLog().add(new FacturaMailLogDTO(factura.getId(), factura.getNumFactura(), factura.getCodCliente(), factura.getMail(),
                "Factura con email vacío."));

        if (printWriterLog != null)
            printWriterLog.println("Factura con email vacío" + tokenInfo);
    }

    private void printLogError(FacturaBIDTO factura, Exception e) {
        logger.error(e.getMessage(), e);

        getLog().add(new FacturaMailLogDTO(factura.getId(), factura.getNumFactura(), factura.getCodCliente(), factura.getMail(), e.getMessage()));

        if (printWriterLog != null)
            printWriterLog.println("Error" + tokenInfo + " - Detalle Error: [ " + e.getMessage() + " ]");
    }

    private void printLogListaVacia() {
        logger.error("Lista vacía.");

        if (printWriterLog != null)
            printWriterLog.println("Factura con email vacío" + tokenInfo);
    }

    private void printLogEnd() {
        logger.info("########### Envío factura/s FINALIZADO ########### ");

        if (printWriterLog != null && StringUtils.isBlank(tokenInfo)) {
            printWriterLog.println(SEPARADOR);
            printWriterLog.println("");
            printWriterLog.println("Hora de Fin: " + (new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME).format(new Date())));
            printWriterLog.println("LT: " + System.currentTimeMillis());
            printWriterLog.println(SEPARADOR);
            printWriterLog.println(" ");
        }

        if (fileWriterLog != null) {
            if (printWriterLog != null) {
                printWriterLog.flush();
                printWriterLog.close();
            }

            try {
                fileWriterLog.close();
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

        printWriterLog = null;
        fileWriterLog = null;
    }

    private void sendEmailNotification() {
        try {
            if (!StringUtils.isBlank(emailNotificacion)) {
                Map<String, String> paramsTemplate = new HashMap<>();

                List<FacturaMailLogDTO> listLog = getLog();

                if (listLog == null || listLog.isEmpty()) {
                    paramsTemplate.put("resumen", utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success"));
                } else {
                    StringBuilder sbuild = null;

                    for (FacturaMailLogDTO item : listLog) {
                        if (sbuild == null) {
                            sbuild = new StringBuilder();
                        } else {
                            sbuild.append(",");
                        }

                        sbuild.append(StringUtils.isNotBlank(item.getNumFactura()) ? item.getNumFactura() : item.getCodFactura()).append(" (Email: ")
                                .append((StringUtils.isBlank(item.getEmail()) ? "no indicado" : item.getEmail())).append(")");
                    }

                    paramsTemplate.put("resumen", utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.fail") + ": "
                            + (sbuild != null ? sbuild.toString() : ""));
                }

                paramsTemplate.put("proceso", "GOSBILLING IMPRESION FACTURAS");

                MailDTO mailDto = new MailDTO();

                mailDto.setSubject("Proceso Envio Impresion Finalizado");
                mailDto.setMails(Arrays.asList(emailNotificacion));
                mailDto.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_RESOURCES_NOTIFICACION_CLIENTE));
                mailDto.setParamsTemplate(paramsTemplate);

                mailBusiness.configFromSystem();
                mailBusiness.sendMail(mailDto);
            }
        } catch (ApiMailException | BusinessMailException | BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * @return Cadena con el asunto del correo a enviar al cliente.
     */
    private String asunto(@Nullable ConfigMailDTO configMail, String fechaEmisionConFormato, Locale locale) {
        if (configMail != null //
                && configMail.getConfig().containsKey(Constantes.Mail.Config.ASUNTO) //
                && StringUtils.isNotBlank(configMail.getConfig().get(Constantes.Mail.Config.ASUNTO))) {

            return configMail.getConfig().get(Constantes.Mail.Config.ASUNTO);
        } else {
            return empresa + ": "
                    + utilsMessages.getMessageLocale(locale.getLanguage(), FinalKeyPropertiesEnum.MESSAGE_PROCESO_IMPRESION_MAIL_SUBJECT) + " "
                    + fechaEmisionConFormato;
        }
    }

    /**
     * @return Lista con las direcciones de correo del cliente.
     */
    private List<String> mails(String mails) {
        List<String> mailList = new ArrayList<>();

        for (String it : UtilsEnum.instance.tokenizer(mails)) {
            if (!StringUtils.isBlank(it)) {
                mailList.add(it.trim());
            }
        }

        return mailList;
    }

    /**
     * @return Adjunto con la factura a enviar al cliente. Si no se ha podido obtener la factura se devuelve el null.
     */
    @Nullable
    private FileDTO attachement(@Nullable ConfigMailDTO configMail, String fechaEmisionConFormato, Long codFactura, String numFactura) {
        byte[] billData;
        FileDTO attachement = null;

        if (configMail != null && configMail.getConfig().containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
            billData = gosResourcesConn.printBill(
                    OrigenPeticionEnum.find(Integer.parseInt(configMail.getConfig().get(Constantes.Mail.Config.Facturas.ORIGEN_PETICION))),
                    codFactura);
        } else {
            billData = gosResourcesConn.printBill(origenPeticion, codFactura);
        }

        if (billData.length > 0) {
            attachement = new FileDTO();
            attachement.setName(nameAttachement(fechaEmisionConFormato, codFactura, numFactura));
            attachement.setData(billData);
        }

        return attachement;
    }

    private void configFormatoFechaEnvioFacturaEmail() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FORMATO_FECHA_EFMAIL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            formatoFechaEnvioFacturaEmail = param.getValor();
        } else {
            formatoFechaEnvioFacturaEmail = FORMATO_MM_YY;
        }
    }

    /**
     * Configura el nombre del cliente para determinar si es necesario personalizar los parametros de la plantilla.
     * 
     * @deprecated Ya tenemos una forma de identificar los clientes mediante el POM.
     */
    @Deprecated(forRemoval = true)
    private void configProcesoImpresionParametrosCliente() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_IMPRESION_PARAMETROS);
        if (param != null) {
            procesoImpresionParametrosCliente = param.getValor();
        } else {
            procesoImpresionParametrosCliente = null;
        }
    }

    private IPersonalizeFacturaMailBusiness getProcesoImpresionFacturaPersonalize(FacturaBIDTO factura, Locale locale) {
        IPersonalizeFacturaMailBusiness procesoImpresionFacturaPersonalize;

        if (StringUtils.equalsIgnoreCase(procesoImpresionParametrosCliente, "ESTABANELL")) {
            procesoImpresionFacturaPersonalize = new PersonalizeFacturaMailBusinessEstabanell(clientesBIBusiness, //
                    facturaBIBusiness, //
                    facturaConceptoBIBusiness, //
                    factura, //
                    locale);
        } else {
            procesoImpresionFacturaPersonalize = new PersonalizeFacturaMailBusinessDefecto();
        }

        return procesoImpresionFacturaPersonalize;
    }

    private Map<String, String> paramsTemplate(IPersonalizeFacturaMailBusiness procesoImpresionFacturaPersonalize, FacturaBIDTO factura,
            Locale locale, String fechaEmisionConFormato) throws BusinessException, RuleException, ApiException {
        Map<String, String> paramsTemplate = new HashMap<>();

        SimpleDateFormat formatMonthName = new SimpleDateFormat("MMMMM", locale);
        SimpleDateFormat formatYear4 = new SimpleDateFormat("yyyy", locale);

        paramsTemplate.put(Constantes.Mail.Templates.EnvioFacturaGenerico.BODY_KEY_EMPRESA, empresa);
        paramsTemplate.put(Constantes.Mail.Templates.EnvioFacturaGenerico.BODY_KEY_ADOBE_LOGO, adobeLogo);
        paramsTemplate.put(Constantes.Mail.Templates.EnvioFacturaGenerico.BODY_KEY_MES_ANIO, fechaEmisionConFormato);
        paramsTemplate.put(Constantes.Mail.Templates.EnvioFacturaGenerico.BODY_KEY_MES_ANIO_TXT, StringUtils
                .capitalize(formatMonthName.format(factura.getFecEmision()).toLowerCase() + " " + formatYear4.format(factura.getFecEmision())));

        if (factura.getCodCliente() != null) {
            paramsTemplate.put(Constantes.Mail.Templates.EnvioFacturaGenerico.BODY_KEY_COD_CLIENTE, factura.getCodCliente().toString());
        }

        procesoImpresionFacturaPersonalize.updateParamsTemplate(paramsTemplate);

        return paramsTemplate;
    }

    private List<FileDTO> inLine(IPersonalizeFacturaMailBusiness procesoImpresionFacturaPersonalize)
            throws BusinessException, RuleException, ApiException {
        List<FileDTO> listInLine = new ArrayList<>();

        procesoImpresionFacturaPersonalize.updateInLine(listInLine);

        return listInLine;
    }

    private FacturaBIDTO mapRowFactura(ResultSet rs) throws SQLException {
        FacturaBIDTO f = new FacturaBIDTO();

        try {
            f.setFecEmision(rs.getDate(COLUMN_FEC_EMISION));
        } catch (SQLException e) {
            throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_FEC_EMISION), e);
        }

        try {
            f.setId(rs.getLong(COLUMN_NUM_FACTINTERNO));
        } catch (SQLException e) {
            throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_NUM_FACTINTERNO), e);
        }

        try {
            f.setMail(rs.getString(COLUMN_TXT_EMAIL));
        } catch (SQLException e) {
            throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_TXT_EMAIL), e);
        }

        /*
         * El campo COD_CLIENTE es necesitario para obtener el locale del cliente, controlamos el error en el caso de no existir
         */
        try {
            f.setCodCliente(rs.getLong(COLUMN_COD_CLIENTE));
        } catch (Exception e) {
            f.setCodCliente(null);
        }

        try {
            f.setNumFactura(rs.getString(COLUMN_NUM_FACTURA));
        } catch (Exception e) {
            f.setNumFactura(null);
        }

        return f;
    }

    private FacturaBIDTO getFactura(long codFactura, String email) throws BusinessException {
        FacturaBIDTO factura = facturaBIBusiness.findHeader(new FacturaBIDTO(codFactura));
        factura.setMail(email);
        return factura;
    }

    private List<FacturaBIDTO> getListFacturas(String query, Long codPeriodo, Long codImpresion, Long codFormaPago) throws BusinessException {
        DataSource dataSource = dsManager.getDataSource();

        if (dataSource == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "dataSource is null.");

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        if (codFormaPago != null) {
            return jdbcTemplate.query(//
                    query, //
                    new String[] { String.valueOf(codPeriodo), String.valueOf(codImpresion), String.valueOf(codFormaPago) }, //
                    new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR }, //
                    new RowMapper<FacturaBIDTO>() {
                        @Override
                        public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                            return mapRowFactura(rs);
                        }
                    });
        } else {
            return jdbcTemplate.query(//
                    query, new String[] { String.valueOf(codPeriodo), String.valueOf(codImpresion) }, //
                    new int[] { Types.VARCHAR, Types.VARCHAR }, //
                    new RowMapper<FacturaBIDTO>() {

                        @Override
                        public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                            return mapRowFactura(rs);
                        }

                    });
        }
    }

    private void config(String fileNameFactura) throws BusinessException {
        configEmpresa(configMail);

        configAdobeLogo();

        configNombreFactura(fileNameFactura);

        configPonerFechaNombreFactura();

        configPonerNumFacturaNombreFactura();

        configTemplate(configMail);

        configDelay(configMail);

        configFileLog();

        configFormatoFechaEnvioFacturaEmail();

        configProcesoImpresionParametrosCliente();
    }

    // Si no está el proceso en ejecución, permite la ejecución
    private boolean sendingWait() {
        synchronized (FacturaMailBusiness.class) {
            if (!isSending()) {
                contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_SENDING, true);
                return true;
            } else {
                return false;
            }
        }
    }

    private void sendingSignal() {
        synchronized (FacturaMailBusiness.class) {
            contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_SENDING, false);
        }
    }

    @Override
    public boolean isSending() {
        return (boolean) contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_SENDING);
    }

    @Override
    public void stopShipping() {
        synchronized (FacturaMailBusiness.class) {
            contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, true);
        }
    }

    private void setStopShipping(boolean stopShipping) {
        synchronized (FacturaMailBusiness.class) {
            contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING, stopShipping);
        }
    }

    private boolean isStopShipping() {
        if (contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING) == null) {
            return false;
        }

        return (boolean) contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_STOP_SHIPPING);
    }

    @Override
    public float getPercentageSent() {
        synchronized (FacturaMailBusiness.class) {
            if (contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT) == null) {
                return 0;
            } else {
                return (Float) contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT);
            }
        }
    }

    private void setPercentageSent(float percentageSent) {
        synchronized (FacturaMailBusiness.class) {
            contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_PERCENTAGE_SENT, percentageSent);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FacturaMailLogDTO> getLog() {
        synchronized (FacturaMailBusiness.class) {
            if (contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_LOG) == null) {
                return new ArrayList<>();
            } else {
                return (List<FacturaMailLogDTO>) contextApp.getAttribute(applicationMapPreKey + KEY_APPLICATION_LOG);
            }
        }
    }

    private void setLog(List<FacturaMailLogDTO> log) {
        synchronized (FacturaMailBusiness.class) {

            if (log.size() > MAX_ROW_LOG)
                log.remove(0);

            contextApp.setAttribute(applicationMapPreKey + KEY_APPLICATION_LOG, log);
        }
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    public void setConfigMailBusiness(IConfigMailBusiness configMailBusiness) {
        this.configMailBusiness = configMailBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}