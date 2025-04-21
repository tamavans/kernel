package es.gossan.kernel.system.communication.mail.business;

import java.io.IOException;
import java.io.Serializable;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;

public class MailBusiness implements IMailBusiness, Serializable {

    private static final long serialVersionUID = -2949558799430203431L;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: Antes de ejecutar el método tiene que ejecutar el método config
         */
        ERROR_1001("1001", "Antes de ejecutar el método tiene que ejecutar el método config"), //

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

        @Override
        public String getLanguageTag() {
            return null;
        }
    }

    private enum ConfigEnum {
        NA, GS_PARAM, CLIENTE, XML
    }

    // Plantillas propias de cada cliente
    public static final String TEMPLATE_DISK_ENVIO_ALARMA_GENERICO = "envio_alarma_generico.vm";
    public static final String TEMPLATE_DISK_ENVIO_NOTIFICACION_GENERICO_INCIDENCIA = "envio_notificacion_generico.vm"; // Utilizado por el gestor
                                                                                                                        // de incidencias.
    public static final String TEMPLATE_DISK_ENVIO_GESTOR_DOCUMENTAL = "envio_gestor_documental.vm";
    public static final String TEMPLATE_DISK_ENVIO_MAIL_BUSCADOR = "envio_mail_buscador.vm";
    public static final String TEMPLATE_DISK_ENVIO_MAIL_EMPTY = "envio_mail_empty.vm";
    public static final String TEMPLATE_DISK_NOTIFICACION_CLIENTE = "notificacion_cliente.vm";
    public static final String TEMPLATE_DISK_CLIENT_NOTIFICACION_PAGO = "notificacion_pago.vm";
    public static final String TEMPLATE_DISK_NOTIFICACION_GENERICO = "notificacion_generico.vm";
    public static final String TEMPLATE_DISK_RECUPERAR_PASS = "recuperar_pass.vm";
    public static final String TEMPLATE_DISK_CHECKPOINT = "checkpoint.vm";
    public static final String TEMPLATE_DISK_ENVIO_FACTURA_GENERICO = "envio_factura_generico.vm";

    // Plantillas genéricas existentes en los recursos de la aplicación
    public static final String PATH_RESOURCES_TEMPLATE = "es/gossan/mail";
    public static final String TEMPLATE_RESOURCES_NOTIFICACION_PROCESO_FINALIZADO = PATH_RESOURCES_TEMPLATE + "/notificacion_proceso_finalizado.vm";
    public static final String TEMPLATE_RESOURCES_ENVIO_MAIL_BUSCADOR = PATH_RESOURCES_TEMPLATE + "/envio_mail_buscador.vm";
    public static final String TEMPLATE_RESOURCES_ENVIO_MAIL_BUSCADOR_NOTIFICACION = PATH_RESOURCES_TEMPLATE + "/envio_mail_buscador_notificacion.vm";
    public static final String TEMPLATE_RESOURCES_NOTIFICACION_CLIENTE = PATH_RESOURCES_TEMPLATE + "/notificacion_cliente.vm";
    public static final String TEMPLATE_RESOURCES_SEGUIMIENTO_INTERNO = PATH_RESOURCES_TEMPLATE + "/seguimiento_interno.vm";
    public static final String TEMPLATE_RESOURCES_RAW = PATH_RESOURCES_TEMPLATE + "/raw.vm";

    private transient IConfigMailBusiness configMailBusiness;
    private transient VelocityEngine velocityEngineDisk;
    private transient VelocityEngine velocityEngineResources;
    private transient JavaMailSender javaMailSenderGossan;

    private transient JavaMailSender javaMailSender = null;
    private String from;
    private String fromName;
    private String reply;

    private ConfigEnum lastConfig = ConfigEnum.NA;
    private long lastCodCliente = -1;
    private String lastXmlFile = null;

    @Override
    public void config() throws BusinessException, MailGosException {
        if (lastConfig != ConfigEnum.GS_PARAM) {
            configJavaMail(configMailBusiness.ofGsParam());

            lastConfig = ConfigEnum.GS_PARAM;
            lastCodCliente = -1;
            lastXmlFile = null;
        }
    }

    @Override
    public void config(long codCliente) throws MailGosException, BusinessException {
        if (codCliente < 1)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0011, "codCliente", "0");

        if (lastConfig != ConfigEnum.CLIENTE || lastCodCliente != codCliente) {
            configJavaMail(configMailBusiness.ofCliente(codCliente));

            lastConfig = ConfigEnum.CLIENTE;
            lastCodCliente = codCliente;
            lastXmlFile = null;
        }
    }

    @Override
    public void config(String xmlFile) throws MailGosException, ParserConfigurationException, IOException, SAXException {
        if (xmlFile == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0010, "xmlFile");

        if (lastConfig != ConfigEnum.XML || !StringUtils.equals(lastXmlFile, xmlFile)) {
            configJavaMail(configMailBusiness.ofProcesoImpresion(xmlFile));

            lastConfig = ConfigEnum.XML;
            lastCodCliente = -1;
            lastXmlFile = xmlFile;
        }
    }

    @Override
    public void config(PIConfigDTO piConfig) throws MailGosException {
        if (piConfig == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0010, "piConfig");

        configJavaMail(configMailBusiness.ofProcesoImpresion(piConfig));
    }

    private void configJavaMail(ConfigMailDTO configMailDto) throws MailGosException {
        if (configMailDto == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0010, "configMailDto");

        if (!configMailDto.getConfig().containsKey(Constantes.Mail.Config.HOST))
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0002, Constantes.Mail.Config.HOST);

        if (!configMailDto.getConfig().containsKey(Constantes.Mail.Config.PORT))
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0002, Constantes.Mail.Config.PORT);

        if (!configMailDto.getConfig().containsKey(Constantes.Mail.Config.USER))
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0002, Constantes.Mail.Config.USER);

        if (!configMailDto.getConfig().containsKey(Constantes.Mail.Config.PASS))
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0002, Constantes.Mail.Config.PASS);

        if (!configMailDto.getConfig().containsKey(Constantes.Mail.Config.FROM))
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0002, Constantes.Mail.Config.FROM);

        // Inicializo las variables globales
        from = null;
        fromName = null;
        reply = null;

        JavaMailSenderImpl jamaMailSenderImpl = new JavaMailSenderImpl();

        jamaMailSenderImpl.setHost(configMailDto.getConfig().get(Constantes.Mail.Config.HOST));
        jamaMailSenderImpl.setPort(Integer.parseInt(configMailDto.getConfig().get(Constantes.Mail.Config.PORT)));
        jamaMailSenderImpl.setUsername(configMailDto.getConfig().get(Constantes.Mail.Config.USER));
        jamaMailSenderImpl.setPassword(configMailDto.getConfig().get(Constantes.Mail.Config.PASS));

        if (configMailDto.getConfig().containsKey(Constantes.Mail.Config.PROTOCOLO)) {
            jamaMailSenderImpl.setProtocol(configMailDto.getConfig().get(Constantes.Mail.Config.PROTOCOLO));
        }

        if (configMailDto.getConfig().containsKey(Constantes.Mail.Config.DEFAULT_ENCODING)) {
            jamaMailSenderImpl.setDefaultEncoding(configMailDto.getConfig().get(Constantes.Mail.Config.DEFAULT_ENCODING));
        }

        if (configMailDto.getProperties() != null && !configMailDto.getProperties().isEmpty()) {
            jamaMailSenderImpl.getJavaMailProperties().putAll(configMailDto.getProperties());
        }

        from = configMailDto.getConfig().get(Constantes.Mail.Config.FROM);

        if (configMailDto.getConfig().containsKey(Constantes.Mail.Config.FROM_NAME)) {
            fromName = configMailDto.getConfig().get(Constantes.Mail.Config.FROM_NAME);
        }

        if (configMailDto.getConfig().containsKey(Constantes.Mail.Config.REPLY)) {
            reply = configMailDto.getConfig().get(Constantes.Mail.Config.REPLY);
        }

        javaMailSender = jamaMailSenderImpl;
    }

    @Override
    public IMailSender externalMail() throws BusinessException, MailGosException {
        if (javaMailSender == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, ClassErrorEnum.ERROR_1001);

        return new MailSender(javaMailSender, velocityEngineResources, velocityEngineDisk, PATH_RESOURCES_TEMPLATE);
    }

    @Override
    public void sendMailAsync(MailDTO mailDto) throws MailGosException, BusinessException {
        if (mailDto == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0001);

        if (javaMailSender == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, ClassErrorEnum.ERROR_1001);

        configFrom(mailDto);

        configFromName(mailDto);

        configReply(mailDto);

        new MailSender(javaMailSender, velocityEngineResources, velocityEngineDisk, PATH_RESOURCES_TEMPLATE).sendMailAsync(mailDto);
    }

    @Override
    public void sendMail(MailDTO mailDto) throws MailGosException, BusinessException {
        if (mailDto == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0001);

        if (javaMailSender == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, ClassErrorEnum.ERROR_1001);

        configFrom(mailDto);

        configFromName(mailDto);

        configReply(mailDto);

        new MailSender(javaMailSender, velocityEngineResources, velocityEngineDisk, PATH_RESOURCES_TEMPLATE).sendMail(mailDto);
    }

    private void configFrom(MailDTO mailDto) {
        if (StringUtils.isBlank(mailDto.getFrom()) && StringUtils.isNotBlank(from)) {
            mailDto.setFrom(from);
        }
    }

    private void configFromName(MailDTO mailDto) {
        if (StringUtils.isBlank(mailDto.getFromName()) && StringUtils.isNotBlank(fromName)) {
            mailDto.setFromName(fromName);
        }
    }

    private void configReply(MailDTO mailDto) {
        if (StringUtils.isBlank(mailDto.getReply()) && StringUtils.isNotBlank(reply)) {
            mailDto.setReply(reply);
        }
    }

    @Override
    public void sendMailNotification(MailDTO mailDto) throws MailGosException, BusinessException {
        if (mailDto == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0001);

        configFrom(mailDto);

        configFromName(mailDto);

        configReply(mailDto);

        new MailSender(javaMailSenderGossan, velocityEngineResources, velocityEngineDisk, PATH_RESOURCES_TEMPLATE).sendMail(mailDto);
    }

    @Override
    public void sendMailNotificationAsync(MailDTO mailDto) throws MailGosException, BusinessException {
        if (mailDto == null)
            throw new MailGosException(ClassIdEnum.CLASS_0030, GenericErrorEnum.ERROR_0001);

        configFrom(mailDto);

        configFromName(mailDto);

        configReply(mailDto);

        new MailSender(javaMailSenderGossan, velocityEngineResources, velocityEngineDisk, PATH_RESOURCES_TEMPLATE).sendMailAsync(mailDto);
    }

    public void setConfigMailBusiness(IConfigMailBusiness configMailBusiness) {
        this.configMailBusiness = configMailBusiness;
    }

    public void setVelocityEngineDisk(VelocityEngine velocityEngineDisk) {
        this.velocityEngineDisk = velocityEngineDisk;
    }

    public void setVelocityEngineResources(VelocityEngine velocityEngineResources) {
        this.velocityEngineResources = velocityEngineResources;
    }

    public void setJavaMailSenderGossan(JavaMailSender javaMailSenderGossan) {
        this.javaMailSenderGossan = javaMailSenderGossan;
    }

}
