package es.gossan.kernel.mq.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.mq.mapper.ListenerMQMapper;
import es.gossan.common.dto.mq.ListenerMQDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ListenerMQBusiness extends AdapterBasicBusiness<ListenerMQDTO, ListenerMQMapper> implements IListenerMQBusiness {

    private static final long serialVersionUID = 4607204298055946150L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
