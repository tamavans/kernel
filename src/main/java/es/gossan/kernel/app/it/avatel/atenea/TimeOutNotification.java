package es.gossan.kernel.app.it.avatel.atenea;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.mail.templates.NotificacionGenerico;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.atenea.ITimeOutNotification;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class TimeOutNotification implements ITimeOutNotification {

    private static final Logger logger = LoggerFactory.getLogger(TimeOutNotification.class);
    private IMailBusiness mailBusiness;
    private IParamGSBusiness paramGSBusiness;

    public void init() {
        // No hacemos nada
    }

    @Override
    public void enviarNotificacion(CreateSubscriberLine line, String ateneaUsername) {

        ParamGSDTO paramMail = null;
        ParamGSDTO paramSubject = null;
        try {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_MAIL);
            paramSubject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_TIMEOUT_ATENEA_SUBJECT);
        } catch (BusinessException e) {
            logger.error("error", e);
        }

        if (paramMail == null //
                || StringUtils.isBlank(paramMail.getValor()) //
                || paramSubject == null //
                || StringUtils.isBlank(paramSubject.getValor()))
            return;

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

        NotificacionGenerico template = new NotificacionGenerico();

        template.setTitle(
                "Timeout ATENEA : Se ha recibido un timeout por parte de ATENEA a las " + sdf.format(new Date()) + " en la siguiente solicitud");
        template.addValue("Usuario ATENEA que realiza la petición: ", ateneaUsername);
        template.addValue("MSISDN padre: ", "-");
        template.addValue("Línea Adicional", "NO");

        if (line instanceof CreateAdditionalLine createAdditionalLine) {
            template.addValue("Línea Adicional", "SI");
            template.addValue("Id Cliente: ", createAdditionalLine.getCustomer().getCustomerId());
            template.addValue("MSISDN padre: ", createAdditionalLine.getParentMsisdn());
        } else {
            template.addValue("Id Cliente: ", ((CreateLine) line).getCustomer().getCustomerId());
        }

        template.addValue("MSISDN Afectado: ", line.getSubscribers().getMsisdn());
        template.addValue("offerId de la tarifa ATENEA que ha contratado: ", Long.toString(line.getSubscribers().getOfferId()));

        MailDTO mailConfig = new MailDTO();
        mailConfig.setSubject(paramSubject.getValor());
        mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(paramMail.getValor())));
        mailConfig.setTemplate(new FileDTO(template.getFile()));
        mailConfig.setParamsTemplate(template.getParams());

        try {
            mailBusiness.configFromSystem();
            mailBusiness.sendMailAsync(mailConfig);
        } catch (BusinessMailException | BusinessException | ApiMailException e) {
            logger.error(e.getMessage(), e);
        }

    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
