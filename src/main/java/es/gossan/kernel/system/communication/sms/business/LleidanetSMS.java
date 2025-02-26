package es.gossan.kernel.system.communication.sms.business;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import es.gossan.helpers.http.RestUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public class LleidanetSMS implements IProveedorSMS {

    private static final Logger logger = LoggerFactory.getLogger(LleidanetSMS.class);

    private String urlEnvio;
    private String user;
    private String pass;
    private String cmail;
    private String ctipo;
    private String clang;
    private String cname;
    private String cid;
    private String src;

    private IUtilsMessages utilsMessages;

    public LleidanetSMS() {
        cmail = null;
        ctipo = null;
        clang = null;
        cname = null;
        cid = null;
    }

    public LleidanetSMS(String user, String pass, String urlEnvio, IUtilsMessages utilsMessages) {
        this();
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.utilsMessages = utilsMessages;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        try {
            List<String> result = new ArrayList<>();
            String data = urlEnvio;

            StringBuilder sbuild = new StringBuilder();
            sbuild.append("<?xml version=\"1.0\" encoding=\"" + ContentType.TEXT_XML.getCharset() + "\"?>");
            sbuild.append("<!DOCTYPE sms SYSTEM \"sms.dtd\">");
            sbuild.append("<userinfo>");
            sbuild.append("<user>").append(user).append("</user>");
            sbuild.append("<password>").append(pass).append("</password>");
            sbuild.append("</userinfo>");
            data += "?xml=" + URLEncoder.encode(sbuild.toString(), ContentType.TEXT_XML.getCharset().name());

            String response = RestUtils.instance.doRequest(Method.POST, null, data, null, null, ContentType.TEXT_XML, ContentType.TEXT_XML,
                    ContentType.TEXT_XML);

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (!StringUtils.isBlank(response)) {
                Document doc = responseToDocument(response);
                XPath xPath = XPathFactory.newInstance().newXPath();
                if (!"100".equalsIgnoreCase(xPath.compile("//result/status").evaluate(doc))) {
                    result.add("ERROR: " + xPath.compile("//result/msg").evaluate(doc));
                } else {
                    result.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_CREDITO) + ": "
                            + xPath.compile("//result/userinfo/credit").evaluate(doc));
                    result.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_ESTADO) + ": "
                            + xPath.compile("//result/userinfo/status").evaluate(doc));
                }
            }

            return result;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private Document responseToDocument(String response) throws SAXException, IOException, ParserConfigurationException {
        Document doc;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();

        try {
            doc = db.parse(new ByteArrayInputStream(response.getBytes(ContentType.TEXT_XML.getCharset())));
        } catch (SAXException | IOException e) {
            // Aunque solicitamos en ISO devuelve en UTF-8
            doc = db.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));
        }

        doc.normalize();

        return doc;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        try {
            String data = urlEnvio;

            StringBuilder sbuild = new StringBuilder();
            sbuild.append("<?xml version=\"1.0\" encoding=\"" + ContentType.TEXT_XML.getCharset() + "\"?>");
            sbuild.append("<!DOCTYPE sms SYSTEM \"sms.dtd\">");
            sbuild.append("<sms>");
            sbuild.append("<user>").append(user).append("</user>");
            sbuild.append("<password>").append(pass).append("</password>");
            sbuild.append("<dst>");
            sbuild.append("<num>").append(destinatario).append("</num>");
            sbuild.append("</dst>");

            if (!StringUtils.isBlank(src)) {
                sbuild.append("<src>").append(src).append("</src>");
            }

            mensaje = mensaje.replace("á", "a");
            mensaje = mensaje.replace("é", "e");
            mensaje = mensaje.replace("í", "i");
            mensaje = mensaje.replace("ó", "o");
            mensaje = mensaje.replace("ú", "u");

            mensaje = mensaje.replace("Á", "A");
            mensaje = mensaje.replace("É", "E");
            mensaje = mensaje.replace("Í", "I");
            mensaje = mensaje.replace("Ó", "O");
            mensaje = mensaje.replace("Ú", "U");

            mensaje = mensaje.replace("€", "E");

            mensaje = mensaje.replace("ç", "Ç");

            sbuild.append("<txt><![CDATA[").append(mensaje).append("]]></txt>");

            if (certificado) {
                if (StringUtils.isBlank(cmail)) {
                    sbuild.append("<delivery_receipt ");
                    if (!StringUtils.isBlank(clang))
                        sbuild.append("lang=").append(clang).append(" ");
                    if (!StringUtils.isBlank(ctipo))
                        sbuild.append("cert_type=").append(ctipo).append(" ");
                    if (!StringUtils.isBlank(cname))
                        sbuild.append("cert_name=").append(cname).append(" ");
                    if (!StringUtils.isBlank(cid))
                        sbuild.append("cert_name_id=").append(cid).append(" ");
                    sbuild.append("/>");
                } else {
                    sbuild.append("<delivery_receipt ");
                    if (!StringUtils.isBlank(clang))
                        sbuild.append("lang=").append(clang).append(" ");
                    if (!StringUtils.isBlank(ctipo))
                        sbuild.append("cert_type=").append(ctipo).append(" ");
                    if (!StringUtils.isBlank(cname))
                        sbuild.append("cert_name=").append(cname).append(" ");
                    if (!StringUtils.isBlank(cid))
                        sbuild.append("cert_name_id=").append(cid).append(" ");
                    sbuild.append(">");
                    sbuild.append(cmail);
                    sbuild.append("</delivery_receipt>");
                }
            }

            sbuild.append("</sms>");
            data += "?xml=" + URLEncoder.encode(sbuild.toString(), ContentType.TEXT_XML.getCharset().name());

            String response = RestUtils.instance.doRequest(Method.POST, null, data, null, null, ContentType.TEXT_XML, ContentType.TEXT_XML,
                    ContentType.TEXT_XML);

            logger.info("##### Envio (" + destinatario + "): >> Request: " + sbuild.toString().replace(user, "*****").replace(pass, "*****")
                    + " >> Response: " + response);

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (!StringUtils.isBlank(response)) {
                Document doc = responseToDocument(response);
                XPath xPath = XPathFactory.newInstance().newXPath();
                if (!"100".equalsIgnoreCase(xPath.compile("//result/status").evaluate(doc))) {
                    String emsg = xPath.compile("//result/msg").evaluate(doc);
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(emsg));
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public LleidanetSMS setCmail(String cmail) {
        this.cmail = cmail;
        return this;
    }

    public LleidanetSMS setCtipo(String ctipo) {
        this.ctipo = ctipo;
        return this;

    }

    public LleidanetSMS setClang(String clang) {
        this.clang = clang;
        return this;
    }

    public LleidanetSMS setCname(String cname) {
        this.cname = cname;
        return this;
    }

    public LleidanetSMS setCid(String cid) {
        this.cid = cid;
        return this;
    }

    public LleidanetSMS setSrc(String src) {
        this.src = src;
        return this;
    }

}
