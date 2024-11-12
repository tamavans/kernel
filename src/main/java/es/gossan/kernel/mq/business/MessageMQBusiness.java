package es.gossan.kernel.mq.business;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.ge.query.QueryActionsDataGEDTO;
import es.gossan.common.dto.mq.ListenerMQDTO;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.mq.connector.GossanMQConnector;
import es.gossan.kernel.mq.mapper.MessageMQMapper;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MessageMQBusiness extends AdapterBasicBusiness<MessageMQDTO, MessageMQMapper> implements IMessageMQBusiness {

    private static final long serialVersionUID = -864217273572582699L;

    private GossanMQConnector gossanMQConnector;
    private ObjectMapper objectMapper;
    private IListenerMQBusiness listenerMQBusiness;
    private IQueueMQBusiness queueMQBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(MessageMQDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje es obligatorio");

        if (StringUtils.isBlank(dto.getMessage())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje del mensaje es obligatorio");
        }

        if (dto.getDateEx() != null && dto.getDateEx().before(new Date())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "La fecha de ejecución debe ser superior a la fecha actual");
        }

        if (dto.getQueue() == null || dto.getQueue().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se indica la cola del mensaje");
        }
    }

    @Override
    public ErrorDTO executeFromQuery(int timeout, String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException {
        if (isMQActive()) {
            try {
                QueryActionsDataGEDTO body = new QueryActionsDataGEDTO();

                body.setData(data);

                String url = new StringBuilder(gossanMQConnector.urlContextService()).append(endPoint).toString();

                ClassicHttpResponse response = HTTPUtils.client.send(timeout, Method.PUT, headers(), url, objectMapper.writeValueAsString(body),
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);

                return HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<ErrorDTO>() {
                });
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }

        return null;
    }

    @Override
    public ErrorDTO executeFromQuery(String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException {
        if (isMQActive()) {
            try {
                QueryActionsDataGEDTO body = new QueryActionsDataGEDTO();

                body.setData(data);

                String url = new StringBuilder(gossanMQConnector.urlContextService()).append(endPoint).toString();

                ClassicHttpResponse response = HTTPUtils.client.send(Method.PUT, headers(), url, objectMapper.writeValueAsString(body),
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);

                return HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<ErrorDTO>() {
                });
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }

        return null;
    }

    @Override
    public MessageMQDTO create(MessageMQDTO dto) throws BusinessException, RuleException, ApiException {

        if (isMQActive()) {
            List<QueueMQDTO> listQueue = queueMQBusiness.find(dto.getQueue());

            if (listQueue != null && !listQueue.isEmpty()) {

                List<ListenerMQDTO> listListener = listenerMQBusiness.find(new ListenerMQDTO(dto.getQueue()));

                if (listListener != null && !listListener.isEmpty()) {

                    return super.create(dto);
                }
            }
        }

        return null;
    }

    private boolean isMQActive() {
        return (gossanMQConnector != null && !StringUtils.isBlank(gossanMQConnector.urlContextService()));
    }

    private Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.AUTHORIZATION, gossanMQConnector.getToken());
        return header;
    }

    public void setGossanMQConnector(GossanMQConnector gossanMQConnector) {
        this.gossanMQConnector = gossanMQConnector;
    }

    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void setListenerMQBusiness(IListenerMQBusiness listenerMQBusiness) {
        this.listenerMQBusiness = listenerMQBusiness;
    }

    public void setQueueMQBusiness(IQueueMQBusiness queueMQBusiness) {
        this.queueMQBusiness = queueMQBusiness;
    }
}
