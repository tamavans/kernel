package es.gossan.kernel.system.communication.sms.business;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.GosRuleConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class SmsUpSMS implements IProveedorSMS {

    private static final Logger logger = LoggerFactory.getLogger(SmsUpSMS.class);

    private String urlEnvio; // https://api.gateway360.com/api/3.0/sms/send
    private String urlConsulta; // https://api.gateway360.com/api/3.0/account/get-balance
    private String apiKey;
    private String nombreProveedor;

    public static class SmsUpSMSResultGetBalance {
        private String balance = null;
        private String currency = null;

        public SmsUpSMSResultGetBalance() {
            // No hacemos nada
        }

        public final String getBalance() {
            return balance;
        }

        public final void setBalance(String balance) {
            this.balance = balance;
        }

        public final String getCurrency() {
            return currency;
        }

        public final void setCurrency(String currency) {
            this.currency = currency;
        }
    }

    public static class SmsUpSMSResultSend {
        private String status = null;
        private String sms_id = null;
        private String custom = null;

        public SmsUpSMSResultSend() {
            // No hacemos nada
        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }

        public final String getSms_id() {
            return sms_id;
        }

        public final void setSms_id(String sms_id) {
            this.sms_id = sms_id;
        }

        public final String getCustom() {
            return custom;
        }

        public final void setCustom(String custom) {
            this.custom = custom;
        }
    }

    public static class SmsUpSMSResponse {
        private String status = null;

        public SmsUpSMSResponse() {
            // No hacemos nada
        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }
    }

    public static class SmsUpSMSResponseGetBalance extends SmsUpSMSResponse {
        private SmsUpSMSResultGetBalance result = null;

        public SmsUpSMSResponseGetBalance() {
            // No hacemos nada
        }

        public final SmsUpSMSResultGetBalance getResult() {
            return result;
        }

        public final void setResult(SmsUpSMSResultGetBalance result) {
            this.result = result;
        }
    }

    public static class SmsUpSMSResponseSend extends SmsUpSMSResponse {

        private List<SmsUpSMSResultSend> result = new ArrayList<>();

        public SmsUpSMSResponseSend() {
            // No hacemos nada
        }

        public final List<SmsUpSMSResultSend> getResult() {
            return result;
        }

        public final void setResult(List<SmsUpSMSResultSend> result) {
            this.result = result;
        }
    }

    public static class SmsUpSMSError {
        private String status = null;
        private String error_id = null;
        private String error_msg = null;

        public SmsUpSMSError() {
            // No hacemos nada
        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }

        public final String getError_id() {
            return error_id;
        }

        public final void setError_id(String error_id) {
            this.error_id = error_id;
        }

        public final String getError_msg() {
            return error_msg;
        }

        public final void setError_msg(String error_msg) {
            this.error_msg = error_msg;
        }
    }

    public static class SmsUpSMSMessage {
        private String from = null;
        private String to = null;
        private String text = null;

        public SmsUpSMSMessage() {
            // No hacemos nada
        }

        public final String getFrom() {
            return from;
        }

        public final void setFrom(String from) {
            this.from = from;
        }

        public final String getTo() {
            return to;
        }

        public final void setTo(String to) {
            this.to = to;
        }

        public final String getText() {
            return text;
        }

        public final void setText(String text) {
            this.text = text;
        }
    }

    public static class SmsUPSMSRequest {
        private String api_key = null;

        public SmsUPSMSRequest() {
            // No hacemos nada
        }

        public final String getApi_key() {
            return api_key;
        }

        public final void setApi_key(String api_key) {
            this.api_key = api_key;
        }
    }

    public static class SmsUPSMSRequestSend extends SmsUPSMSRequest {
        private List<SmsUpSMSMessage> messages = new ArrayList<>();

        public SmsUPSMSRequestSend() {
            // No hacemos nada
        }

        public final List<SmsUpSMSMessage> getMessages() {
            return messages;
        }

        public final void setMessages(List<SmsUpSMSMessage> messages) {
            this.messages = messages;
        }
    }

    public SmsUpSMS() {
    }

    public SmsUpSMS(String apiKey, String nombreProveedor, String urlEnvio, String urlConsulta) {
        this.apiKey = apiKey;
        this.nombreProveedor = nombreProveedor;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException, RuleException {
        ClassicHttpResponse vClassicHttpResponse;
        SmsUpSMSResponseGetBalance vSmsUpSMSResponseGetBalance;
        ObjectMapper vObjectMapper = new ObjectMapper();
        SmsUPSMSRequest vSmsUPSMSRequest;
        List<String> vCreditos = null;

        if (this.urlConsulta != null && !StringUtils.isBlank(this.urlConsulta)) {
            try {
                vSmsUPSMSRequest = new SmsUPSMSRequestSend();

                vSmsUPSMSRequest.setApi_key(this.apiKey);

                vObjectMapper.setSerializationInclusion(Include.NON_NULL);
                vObjectMapper.setDateFormat(new SimpleDateFormat("d/M/yyyy"));
                vObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

                vClassicHttpResponse = HTTPUtils.client.send(Method.POST, null, this.urlConsulta, vObjectMapper.writeValueAsString(vSmsUPSMSRequest),
                        ContentType.APPLICATION_JSON);

                vSmsUpSMSResponseGetBalance = response(vClassicHttpResponse, vObjectMapper, new TypeReference<SmsUpSMSResponseGetBalance>() {
                });

                vCreditos = new ArrayList<>();

                vCreditos.add(vSmsUpSMSResponseGetBalance.getResult().getBalance() + " " + vSmsUpSMSResponseGetBalance.getResult().getCurrency());

            } catch (GosRuleConnectionException ex) {
                throw new RuleException(ex, ex.getMessage());
            } catch (GosConnectionException | JsonProcessingException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }

        return vCreditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException {
        ClassicHttpResponse vClassicHttpResponse;
        SmsUpSMSResponseSend vSmsUpSMSResponseSend;
        ObjectMapper vObjectMapper = new ObjectMapper();
        SmsUPSMSRequestSend vSmsUPSMSRequestSend;
        SmsUpSMSMessage vMessage;

        try {
            logger.info("##### Envio (" + destinatario + "): >> ");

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

            vSmsUPSMSRequestSend = new SmsUPSMSRequestSend();
            vMessage = new SmsUpSMSMessage();

            vMessage.setFrom(this.nombreProveedor);
            vMessage.setTo("34" + destinatario);
            vMessage.setText(new String(mensaje.getBytes(), StandardCharsets.ISO_8859_1));

            vSmsUPSMSRequestSend.setApi_key(this.apiKey);
            vSmsUPSMSRequestSend.getMessages().add(vMessage);

            vObjectMapper.setSerializationInclusion(Include.NON_NULL);
            vObjectMapper.setDateFormat(new SimpleDateFormat("d/M/yyyy"));
            vObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            Map<String, String> header = new HashMap<>();
            header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

            vClassicHttpResponse = HTTPUtils.client.send(Method.POST, header, this.urlEnvio, vObjectMapper.writeValueAsString(vSmsUPSMSRequestSend),
                    ContentType.APPLICATION_JSON);

            vSmsUpSMSResponseSend = response(vClassicHttpResponse, vObjectMapper, new TypeReference<SmsUpSMSResponseSend>() {
            });

            logger.info(vObjectMapper.writeValueAsString(vSmsUpSMSResponseSend));
        } catch (GosRuleConnectionException ex) {
            throw new RuleException(ex, ex.getMessage());
        } catch (GosConnectionException | JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private <B> B response(ClassicHttpResponse pResponse, ObjectMapper omapper, TypeReference<B> typeReference)
            throws GosConnectionException, GosRuleConnectionException, JsonProcessingException {

        if (pResponse == null) {
            throw new GosConnectionException("Response null");
        }

        switch (pResponse.getCode()) {
            case HttpStatus.SC_OK:
                return HTTPUtils.client.readResponseOtherEntity(pResponse, omapper, typeReference);

            case HttpStatus.SC_BAD_REQUEST, HttpStatus.SC_UNAUTHORIZED, HttpStatus.SC_FORBIDDEN:
                SmsUpSMSError vSmsUpSMSError = HTTPUtils.client.readResponseOtherEntity(pResponse, omapper, new TypeReference<SmsUpSMSError>() {
                });

                logger.info(omapper.writeValueAsString(vSmsUpSMSError));

                throw new GosRuleConnectionException(vSmsUpSMSError.error_msg);

            default:
                throw new GosConnectionException(pResponse.toString());
        }
    }
}
