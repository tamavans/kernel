package es.gossan.kernel.app.it.avatel.atenea;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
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

        MailDTO mailConfig = new MailDTO();
        mailConfig.setSubject(paramSubject.getValor());
        mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(paramMail.getValor())));
        mailConfig.setTemplate(new FileDTO(Constantes.Mail.Templates.NotificacionGenerico.FILE));

        Map<String, Object> data = new HashMap<>();
        Map<String, String> values = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);
        data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_TITLE,
                "Timeout ATENEA : Se ha recibido un timeout por parte de ATENEA a las " + sdf.format(new Date()) + " en la siguiente solicitud");
        data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_VALUES, values);
        values.put("Usuario ATENEA que realiza la petición: ", ateneaUsername);
        values.put("MSISDN padre: ", "-");
        values.put("Línea Adicional", "NO");

        if (line instanceof CreateAdditionalLine) {
            values.put("Línea Adicional", "SI");
            values.put("Id Cliente: ", ((CreateAdditionalLine) line).getCustomer().getCustomerId());
            values.put("MSISDN padre: ", ((CreateAdditionalLine) line).getParentMsisdn());
        } else {
            values.put("Id Cliente: ", ((CreateLine) line).getCustomer().getCustomerId());
        }

        values.put("MSISDN Afectado: ", line.getSubscribers().getMsisdn());
        values.put("offerId de la tarifa ATENEA que ha contratado: ", Long.toString(line.getSubscribers().getOfferId()));

        mailConfig.setParamsTemplate(data);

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
