package es.gossan.kernel.system.communication.mail.business;

import es.gossan.common.dto.mail.MailDTO;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessMailException;

public interface IMailSender {
    void sendMail(final MailDTO dto) throws BusinessMailException, ApiMailException;

    void sendMailAsync(MailDTO dto) throws ApiMailException;
}
