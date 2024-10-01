package es.gossan.kernel.mq.business;

import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.mq.mapper.QueueMQMapper;

public interface IQueueMQBusiness extends IBasicBusiness<QueueMQDTO, QueueMQMapper> {
}
