package es.gossan.kernel.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;

import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class EsendexSMS implements IProveedorSMS {

    private static final String TXT_CODIFICACION = "ISO-8859-1";

    private static final Logger logger = LoggerFactory.getLogger(EsendexSMS.class);

    private String urlEnvio;
    private String account;
    private String user;
    private String pass;

    public EsendexSMS() {
    }

    public EsendexSMS(String user, String pass, String urlEnvio, String account) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.account = account;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        return Arrays.asList("");
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        try {
            String data = "";
            // https://www.esendex.com/secure/messenger/formpost/SendSMS.aspx?username=xxx@xxx.com&account=ex000xxxx&password=xxx&recipient=xxx&body=xxx&plaintext=1
            data = urlEnvio + "?";
            // https://www.esendex.com/secure/messenger/formpost/SendSMS.aspx?

            data += "username=" + URLEncoder.encode(user, TXT_CODIFICACION);
            data += "&account=" + URLEncoder.encode(account, TXT_CODIFICACION);
            data += "&password=" + URLEncoder.encode(pass, TXT_CODIFICACION);
            data += "&recipient=" + URLEncoder.encode(destinatario, TXT_CODIFICACION);
            data += "&body=" + URLEncoder.encode(mensaje, TXT_CODIFICACION);
            data += "&plaintext=1";

            ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, data, null, null);

            // Get hold of the response entity
            HttpEntity entity = response.getEntity();

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (entity != null) {
                try (BufferedReader rd = new BufferedReader(new InputStreamReader(entity.getContent()))) {
                    String line;
                    logger.info("##### Envio: >>");
                    while ((line = rd.readLine()) != null) {
                        logger.info(line);
                    }
                    line = null;
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}
