package es.gossan.kernel.app.ge.query.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.query.QueryProcessGEDTO;
import es.gossan.kernel.app.ge.query.mapper.QueryProcessGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueryProcessGEBusiness extends AdapterBasicBusiness<QueryProcessGEDTO, QueryProcessGEMapper> implements IQueryProcessGEBusiness {

    private static final long serialVersionUID = -7166332648909068489L;

    @Override
    public void init() {
        // No hacemos nada
    }
}