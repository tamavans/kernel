package es.gossan.kernel.system.communication.mail.business;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;

public interface IMailBusiness {

    IMailSender externalMail() throws BusinessException, MailGosException;

    void sendMail(MailDTO dto) throws MailGosException, BusinessException;

    void sendMailAsync(MailDTO dto) throws MailGosException, BusinessException;

    void config() throws BusinessException, MailGosException;

    void config(long codCliente) throws MailGosException, BusinessException;

    void config(String xmlFile) throws MailGosException, ParserConfigurationException, IOException, SAXException;

    void config(PIConfigDTO piConfig) throws MailGosException;

    void sendMailNotification(MailDTO mailDto) throws MailGosException, BusinessException;

    void sendMailNotificationAsync(MailDTO mailDto) throws MailGosException, BusinessException;

}
