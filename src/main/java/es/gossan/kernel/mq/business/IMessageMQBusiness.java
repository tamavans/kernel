package es.gossan.kernel.mq.business;

import java.util.List;
import java.util.Map;

import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.mq.mapper.MessageMQMapper;

public interface IMessageMQBusiness extends IBasicBusiness<MessageMQDTO, MessageMQMapper> {

    ErrorDTO executeFromQuery(String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException;

    ErrorDTO executeFromQuery(int timeout, String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException;

}
