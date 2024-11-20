package es.gossan.kernel.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class TxtlocalSMS implements IProveedorSMS {

    private static final String TXT_CODIFICACION = "UTF-8";
    private static final String ETIQUETA_SMS = "sms";
    private static final String STATUS_SUCCESS = "success";

    private static final Logger logger = LoggerFactory.getLogger(TxtlocalSMS.class);

    private String urlEnvio; // http://api.txtlocal.com/send/
    private String urlConsulta; // http://api.txtlocal.com/balance/
    private String user;
    private String pass;
    private String remitente;
    private String apiKey;
    private Boolean test;

    public TxtlocalSMS() {
    }

    public TxtlocalSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente, String apikey, Boolean test) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
        this.apiKey = apikey;
        this.test = test;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        List<String> creditos = null;
        BufferedReader rd = null;
        ObjectMapper mapper = new ObjectMapper();
        TxtlocalSMSConsultaCreditos result;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                creditos = new ArrayList<>();

                String data = urlConsulta + "?";

                if (StringUtils.isBlank(this.apiKey)) {
                    data += "username=" + URLEncoder.encode(user, TXT_CODIFICACION);
                    data += "&hash=" + URLEncoder.encode(pass, TXT_CODIFICACION);
                } else {
                    data += "apiKey=" + URLEncoder.encode(apiKey, TXT_CODIFICACION);
                }

                // Send data
                URL url = new URL(data);
                URLConnection conn = url.openConnection();
                conn.setDoOutput(true);

                // Get the response
                rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String line;
                StringBuilder sbResult = new StringBuilder();
                while ((line = rd.readLine()) != null) {
                    sbResult.append(line + " ");
                }
                rd.close();

                result = mapper.readValue(sbResult.toString(), TxtlocalSMSConsultaCreditos.class);

                if (result.getStatus().compareToIgnoreCase(STATUS_SUCCESS) == 0) {
                    creditos.add(result.getBalance().get(ETIQUETA_SMS).toString());
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sbResult.toString());
                }
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            } finally {
                if (rd != null) {
                    try {
                        rd.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
        return creditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        BufferedReader rd = null;
        ObjectMapper mapper = new ObjectMapper();
        TxtlocalSMSEnviarSMS result;

        try {
            destinatario = destinatario.replace(";", ",");

            String data = "";

            data = urlEnvio + "?";

            if (StringUtils.isBlank(this.apiKey)) {
                data += "username=" + URLEncoder.encode(this.user, TXT_CODIFICACION);
                data += "&hash=" + URLEncoder.encode(this.pass, TXT_CODIFICACION);
            } else {
                data += "apiKey=" + URLEncoder.encode(this.apiKey, TXT_CODIFICACION);
            }

            data += "&message=" + URLEncoder.encode(mensaje, TXT_CODIFICACION);
            data += "&sender=" + URLEncoder.encode(this.remitente, TXT_CODIFICACION);
            data += "&numbers=" + URLEncoder.encode(destinatario, TXT_CODIFICACION);
            if (this.test) {
                data += "&test=" + URLEncoder.encode("true", TXT_CODIFICACION); // No se enviará el SMS
                logger.info("##### URL : >> " + data);
            }

            // Send data
            URL url = new URL(data);
            URLConnection conn = url.openConnection();
            conn.setDoOutput(true);

            // Get the response
            rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder sbResult = new StringBuilder();
            while ((line = rd.readLine()) != null) {
                sbResult.append(line + " ");
            }
            rd.close();

            result = mapper.readValue(sbResult.toString(), TxtlocalSMSEnviarSMS.class);

            if ((result.getStatus().compareToIgnoreCase(STATUS_SUCCESS) == 0)) {
                logger.info("##### Envio (" + destinatario + "): >> " + sbResult.toString());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sbResult.toString());
            }

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        } finally {
            if (rd != null) {
                try {
                    rd.close();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
    }

    protected class TxtlocalSMSConsultaCreditos {

        private String status;
        private Map<String, Integer> balance;

        public final String getStatus() {
            return status;
        }

        public final Map<String, Integer> getBalance() {
            return balance;
        }

        public final void setStatus(String status) {
            this.status = status;
        }

        public final void setBalance(Map<String, Integer> balance) {
            this.balance = balance;
        }
    }

    protected class TxtlocalSMSEnviarSMS {
        private Boolean test_mode;
        private Integer balance;
        private Integer batchId;
        private Integer cost;
        private Integer num_messages;
        private Map<String, Object> message;
        private String receipt_url;
        private String custom;
        private Map<String, Object> messages[];
        private String status;

        public final Boolean getTest_mode() {
            return test_mode;
        }

        public final Integer getBalance() {
            return balance;
        }

        public final Integer getBatchId() {
            return batchId;
        }

        public final Integer getCost() {
            return cost;
        }

        public final Integer getNum_messages() {
            return num_messages;
        }

        public final Map<String, Object> getMessage() {
            return message;
        }

        public final String getReceipt_url() {
            return receipt_url;
        }

        public final String getCustom() {
            return custom;
        }

        public final Map<String, Object>[] getMessages() {
            return messages;
        }

        public final String getStatus() {
            return status;
        }

        public final void setTest_mode(Boolean test_mode) {
            this.test_mode = test_mode;
        }

        public final void setBalance(Integer balance) {
            this.balance = balance;
        }

        public final void setBatchId(Integer batchId) {
            this.batchId = batchId;
        }

        public final void setCost(Integer cost) {
            this.cost = cost;
        }

        public final void setNum_messages(Integer num_messages) {
            this.num_messages = num_messages;
        }

        public final void setMessage(Map<String, Object> message) {
            this.message = message;
        }

        public final void setReceipt_url(String receipt_url) {
            this.receipt_url = receipt_url;
        }

        public final void setCustom(String custom) {
            this.custom = custom;
        }

        public final void setMessages(Map<String, Object>[] messages) {
            this.messages = messages;
        }

        public final void setStatus(String status) {
            this.status = status;
        }
    }
}