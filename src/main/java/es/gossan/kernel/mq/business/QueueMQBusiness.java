package es.gossan.kernel.mq.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.mq.mapper.QueueMQMapper;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueueMQBusiness extends AdapterBasicBusiness<QueueMQDTO, QueueMQMapper> implements IQueueMQBusiness {

    private static final long serialVersionUID = -3738623331861750283L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
