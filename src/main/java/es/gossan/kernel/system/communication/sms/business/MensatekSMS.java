package es.gossan.kernel.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class MensatekSMS implements IProveedorSMS {

    private static final Logger logger = LoggerFactory.getLogger(MensatekSMS.class);

    private String urlEnvio;
    private String urlConsulta;
    private String user;
    private String pass;
    private String remitente;
    private String mailReport;
    private String report;

    public MensatekSMS() {
    }

    public MensatekSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente, String mailReport, String report) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
        this.mailReport = mailReport;
        this.report = report;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        String surl = "";
        List<String> creditos = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                creditos = new ArrayList<>();

                // Send data : "http://api.mensatek.com/v4/creditos.php"
                surl = urlConsulta + "?";
                surl += "Correo=" + URLEncoder.encode(user, StandardCharsets.ISO_8859_1);
                surl += "&Passwd=" + URLEncoder.encode(pass, StandardCharsets.ISO_8859_1);

                ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, surl, null, null);

                // Get hold of the response entity
                HttpEntity entity = response.getEntity();

                // If the response does not enclose an entity, there is no need
                // to worry about connection release
                if (entity != null) {
                    try (BufferedReader rd = new BufferedReader(new InputStreamReader(entity.getContent()))) {
                        String linea = null;
                        while ((linea = rd.readLine()) != null) {
                            if ((StringUtils.indexOf(linea, "Cred:")) >= 0) {
                                creditos.add(StringUtils.replace(linea, "Cred:", "").trim());
                            }
                        }
                        linea = null;
                    }
                }
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return creditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        try {
            String data = urlEnvio + "?";

            data += "Destinatarios=" + URLEncoder.encode(destinatario, StandardCharsets.ISO_8859_1);
            data += "&Correo=" + URLEncoder.encode(user, StandardCharsets.ISO_8859_1);
            data += "&Passwd=" + URLEncoder.encode(pass, StandardCharsets.ISO_8859_1);
            data += "&Mensaje=" + URLEncoder.encode(mensaje, StandardCharsets.ISO_8859_1);
            data += "&Remitente=" + URLEncoder.encode(remitente, StandardCharsets.ISO_8859_1);
            data += "&Flash=" + URLEncoder.encode("1", StandardCharsets.ISO_8859_1);
            data += "&Report=" + URLEncoder.encode(this.report, StandardCharsets.ISO_8859_1);

            if (!StringUtils.isBlank(mailReport)) {
                data += "&EmailReport=" + URLEncoder.encode(mailReport, StandardCharsets.ISO_8859_1);
            }

            data += "&Descuento=" + URLEncoder.encode("0", StandardCharsets.ISO_8859_1);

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
