package es.gossan.kernel.system.communication.mail.business;

import es.gossan.common.dto.mail.MailDTO;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;

public interface IMailSender {
    void sendMail(final MailDTO dto) throws MailGosException;

    void sendMailAsync(MailDTO dto) throws MailGosException;
}
