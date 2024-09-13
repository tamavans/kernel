package es.gossan.kernel.app.ge.query.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.query.QueryActionsGEDTO;
import es.gossan.kernel.app.ge.query.mapper.QueryActionsGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueryActionsGEBusiness extends AdapterBasicBusiness<QueryActionsGEDTO, QueryActionsGEMapper> implements IQueryActionsGEBusiness {

    private static final long serialVersionUID = -1622226987395754582L;

    @Override
    public void init() {
        // No hacemos nada
    }

}