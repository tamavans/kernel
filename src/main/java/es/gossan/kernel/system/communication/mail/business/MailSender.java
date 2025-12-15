package es.gossan.kernel.system.communication.mail.business;

import java.io.StringWriter;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;

public class MailSender implements IMailSender {

    private static final Logger logger = LoggerFactory.getLogger(MailSender.class);

    private JavaMailSender javaMailSender;
    private VelocityEngine velocityEngineResources;
    private VelocityEngine velocityEngineDisk;
    private String pathResourcesTemplate;

    private static final Executor executor = Executors.newSingleThreadExecutor();

    public MailSender(JavaMailSender javaMailSender, VelocityEngine velocityEngineResources, VelocityEngine velocityEngineDisk,
            String pathResourcesTemplate) {
        this.javaMailSender = javaMailSender;
        this.velocityEngineResources = velocityEngineResources;
        this.velocityEngineDisk = velocityEngineDisk;
        this.pathResourcesTemplate = pathResourcesTemplate;
    }

    @Override
    public void sendMail(MailDTO dto) throws BusinessMailException, ApiMailException {

        validate(dto);

        try {
            submit(dto, configMimeMessagePreparator(dto));
        } catch (Exception ex) {
            throw new BusinessMailException(ex.getMessage(), ex);
        }
    }

    @Override
    public void sendMailAsync(MailDTO dto) throws ApiMailException {
        validate(dto);

        executor.execute(() -> {
            try {
                submit(dto, configMimeMessagePreparator(dto));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        });
    }

    private void validate(MailDTO dto) throws ApiMailException {
        if (dto == null)
            throw new ApiMailException(ClassIdEnum.CLASS_MAILS_ENDER, GenericErrorEnum.ERROR_0001);

        if (dto.getTemplate() == null || StringUtils.isBlank(dto.getTemplate().getName()))
            throw new ApiMailException(ClassIdEnum.CLASS_MAILS_ENDER, GenericErrorEnum.ERROR_0002, "template");

        if ((dto.getMails() == null || dto.getMails().isEmpty()) //
                && (dto.getCcmails() == null || dto.getCcmails().isEmpty()) //
                && (dto.getBccmails() == null || dto.getBccmails().isEmpty()))
            throw new ApiMailException(ClassIdEnum.CLASS_MAILS_ENDER, GenericErrorEnum.ERROR_0002, "mails");

        if (StringUtils.isBlank(dto.getFrom()))
            throw new ApiMailException(ClassIdEnum.CLASS_MAILS_ENDER, GenericErrorEnum.ERROR_0002, "from");

        if (StringUtils.isBlank(dto.getSubject()))
            throw new ApiMailException(ClassIdEnum.CLASS_MAILS_ENDER, GenericErrorEnum.ERROR_0002, "subject");

    }

    private MimeMessagePreparator configMimeMessagePreparator(MailDTO dto) {
        return new MimeMessagePreparator() {

            public void prepare(MimeMessage mimeMessage) throws Exception {

                MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());

                message.setSubject(dto.getSubject());

                if (!StringUtils.isBlank(dto.getReply())) {
                    if (!StringUtils.isBlank(dto.getReplyName())) {
                        message.setReplyTo(dto.getReply(), dto.getReplyName());
                    } else {
                        message.setReplyTo(dto.getReply());
                    }
                }

                if (!StringUtils.isBlank(dto.getFromName())) {
                    message.setFrom(dto.getFrom(), dto.getFromName());
                } else {
                    message.setFrom(dto.getFrom());
                }

                // Adjuntos
                if (dto.getAttachements() != null) {
                    for (FileDTO item : dto.getAttachements()) {
                        if (!StringUtils.isBlank(item.getName()) && item.getData() != null) {
                            message.addAttachment(item.getName(), new ByteArrayResource(item.getData()));
                        }
                    }
                }

                // Informamos los destinatarios
                if (dto.getMails() != null && !dto.getMails().isEmpty())
                    message.setTo(dto.getMails().toArray(new String[dto.getMails().size()]));

                if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                    message.setCc(dto.getCcmails().toArray(new String[dto.getCcmails().size()]));

                if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                    message.setBcc(dto.getBccmails().toArray(new String[dto.getBccmails().size()]));

                // Generar el correo a partir de la plantilla.
                message.setText(mergeTemplateIntoString(dto), true);

                if (dto.getInline() != null) {
                    for (FileDTO inLineLoop : dto.getInline()) {
                        message.addInline(inLineLoop.getName(), new ByteArrayDataSource(inLineLoop.getData(), inLineLoop.getType()));
                    }
                }
            }
        };
    }

    public String mergeTemplateIntoString(MailDTO dto) {
        // Determinamos que VelocityEngine tenemos utilizar, Dick o Resources
        VelocityEngine velocityEngine;
        String templateName;

        templateName = dto.getTemplate().getName();

        if (templateName.contains(pathResourcesTemplate)) {
            velocityEngine = velocityEngineResources;
        } else {
            // Si no existe la pantilla en disco, la tomamos de los recursos
            if (velocityEngineDisk.resourceExists(templateName)) {
                velocityEngine = velocityEngineDisk;
            } else {
                templateName = pathResourcesTemplate + (StringUtils.endsWith(pathResourcesTemplate, "/") ? StringUtils.EMPTY : "/") + templateName;
                velocityEngine = velocityEngineResources;
            }
        }

        // Map that contains model names as keys and model objects as values for velocity
        Map<String, Object> model = new HashMap<>();

        if (dto.getParamsTemplate() != null) {
            for (Entry<String, ?> entryValue : dto.getParamsTemplate().entrySet()) {
                model.put(entryValue.getKey(), entryValue.getValue());
            }
        }

        if (dto.getTemplate().getData() == null) {
            return VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, templateName, StandardCharsets.UTF_8.name(), model);
        } else {
            StringWriter writer = new StringWriter();

            velocityEngine.evaluate(new VelocityContext(model), writer, templateName, new String(dto.getTemplate().getData()));

            return writer.toString();
        }
    }

    private void submit(MailDTO dto, MimeMessagePreparator mimeMessagePreparator) {
        logger.debug("Enviando mail...");

        try {
            javaMailSender.send(mimeMessagePreparator);

            if (dto.getMails() != null && !dto.getMails().isEmpty())
                logger.debug("Mail enviado: {}", dto.getMails());

            if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                logger.debug("Mail CC enviado: {}", dto.getCcmails());

            if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                logger.debug("Mail BCC enviado: {}", dto.getBccmails());
        } catch (MailException me) {
            if (me.getRootCause() instanceof ConnectException) {
                logger.info("Reintento de envío...");

                javaMailSender.send(mimeMessagePreparator);

                logger.debug("Mail enviado: {}", dto.getMails());
            } else {
                throw me;
            }
        }
    }
}
