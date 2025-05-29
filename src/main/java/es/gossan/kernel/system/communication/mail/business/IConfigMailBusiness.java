package es.gossan.kernel.system.communication.mail.business;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.springframework.lang.Nullable;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;

public interface IConfigMailBusiness {

    @Nullable
    ConfigMailDTO fromGsParam() throws BusinessException;

    /**
     * Devuelve la configuración del cliente de correo electrónica atendiendo a la configuración de la empresa o categoría del cliente Gossan.
     * 
     * @return Configuración a aplicar en el cliente de correo electrónico o Null si no existe configuración específica para el cliente Gossan.
     */
    @Nullable
    ConfigMailDTO fromCliente(long codCliente) throws BusinessException;

    @Nullable
    ConfigMailDTO fromProcesoImpresion(@Nullable PIConfigDTO piConfig);

    @Nullable
    ConfigMailDTO fromProcesoImpresion(@Nullable String xmlFile) throws ParserConfigurationException, IOException, SAXException;

    @Nullable
    ConfigMailDTO fromSystem() throws MailGosException;

}
