package es.gossan.kernel.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class BulkSMS implements IProveedorSMS {

    private static final String ENCODING = "ISO-8859-1";

    private static final Logger logger = LoggerFactory.getLogger(BulkSMS.class);

    private String bulkURLEnvio;
    private String bulkURLConsulta;
    private String bulksUser;
    private String bulksPass;

    public BulkSMS() {
    }

    public BulkSMS(String user, String pass, String urlEnvio, String urlConsulta) {
        this.bulksUser = user;
        this.bulksPass = pass;
        this.bulkURLEnvio = urlEnvio;
        this.bulkURLConsulta = urlConsulta;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        String data = "";
        List<String> creditosBulk = null;
        if (bulkURLConsulta != null && !StringUtils.isBlank(bulkURLConsulta)) {
            OutputStreamWriter wr = null;
            BufferedReader rd = null;
            try {
                creditosBulk = new ArrayList<>();

                // Send data : "http://bulksms.com.es:5567/eapi/user/get_credits/1/1.1"
                data += "username=" + URLEncoder.encode(bulksUser, ENCODING);
                data += "&password=" + URLEncoder.encode(bulksPass, ENCODING);

                URL url = new URL(bulkURLConsulta);

                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);
                wr = new OutputStreamWriter(conn.getOutputStream());
                wr.write(data);
                wr.flush();

                // If the response does not enclose an entity, there is no need
                // to worry about connection release
                rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String linea = null;
                int x = 0;
                while ((linea = rd.readLine()) != null) {
                    if ((x = StringUtils.indexOf(linea, "|")) > 0) {
                        creditosBulk.add(StringUtils.replace(StringUtils.substring(linea, x), "|", ""));
                    } else {
                        creditosBulk.add(linea);
                    }
                }
                linea = null;
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            } finally {
                if (wr != null) {
                    try {
                        wr.close();
                    } catch (Exception ex) {
                        logger.warn(ex.getMessage(), ex);
                    }
                }
                if (rd != null) {
                    try {
                        rd.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
        return creditosBulk;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        BufferedReader rd = null;
        OutputStreamWriter wr = null;
        try {

            String data = "";

            /*
             * If your firewall blocks access to port 5567, you can fall back to port 80: URL url = new
             * URL("http://bulksms.com.es/eapi/submission/send_sms/2/2.0"); (See FAQ for more details.)
             */
            /*
             * Note the suggested encoding for certain parameters, notably the username, password and especially the message. ISO-8859-1 is
             * essentially the character set that we use for message bodies, with a few exceptions for e.g. Greek characters. For a full list, see:
             * http://bulksms.com.es/docs/eapi/submission/character_encoding/
             */
            data += "username=" + URLEncoder.encode(bulksUser, ENCODING);
            data += "&password=" + URLEncoder.encode(bulksPass, ENCODING);
            data += "&message=" + URLEncoder.encode(mensaje, ENCODING);
            data += "&want_report=1&routing_group=2";
            data += "&msisdn=34" + destinatario;

            URL url = new URL(bulkURLEnvio);

            URLConnection conn = url.openConnection();
            conn.setDoOutput(true);
            wr = new OutputStreamWriter(conn.getOutputStream());
            wr.write(data);
            wr.flush();

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            logger.info("##### Envio (" + destinatario + "): >> ");
            while ((line = rd.readLine()) != null) {
                logger.info(line);
                if (StringUtils.contains(line, "FAILED_")) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, line);
                }
            }
            line = null;

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        } finally {
            if (wr != null) {
                try {
                    wr.close();
                } catch (Exception ex) {
                    logger.warn(ex.getMessage(), ex);
                }
            }
            if (rd != null) {
                try {
                    rd.close();
                } catch (IOException e) {
                    logger.warn(e.getMessage(), e);
                }
            }
        }
    }
}
