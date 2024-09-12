package es.gossan.kernel.app.sp.incidencias.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasFirmasSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasFirmasSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasFirmasSPBusiness extends AdapterBasicBusiness<IncidenciasFirmasSPDTO, IncidenciasFirmasSPMapper>
        implements IIncidenciasFirmasSPBusiness {

    private static final long serialVersionUID = 4884465028816466684L;

    @Override
    public void init() {
        // No hacemos nada
    }
}