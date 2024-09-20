package es.gossan.kernel.app.sp.incidencias.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.SubIncidenciaSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.SubIncidenciaSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SubIncidenciaSPBusiness extends AdapterBasicBusiness<SubIncidenciaSPDTO, SubIncidenciaSPMapper> implements ISubIncidenciaSPBusiness {

    private static final long serialVersionUID = -8508291810411179201L;

    @Override
    public void init() {
        // No hacemos nada
    }
}