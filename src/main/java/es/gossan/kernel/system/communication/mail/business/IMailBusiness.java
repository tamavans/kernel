package es.gossan.kernel.system.communication.mail.business;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;

public interface IMailBusiness {

    IMailSender getMailSender() throws BusinessException, BusinessMailException;

    void sendMail(MailDTO dto) throws BusinessMailException, BusinessException, ApiMailException;

    void sendMailAsync(MailDTO dto) throws BusinessMailException, BusinessException, ApiMailException;

    void configFromGsParam() throws BusinessException, BusinessMailException;

    void configFromCliente(long codCliente) throws BusinessMailException, BusinessException;

    void configFromProcesoImpresion(String xmlFile) throws BusinessMailException, ParserConfigurationException, IOException, SAXException;

    void configFromProcesoImpresion(PIConfigDTO piConfig) throws BusinessMailException;

    void configFromSystem() throws BusinessException, BusinessMailException;

}
