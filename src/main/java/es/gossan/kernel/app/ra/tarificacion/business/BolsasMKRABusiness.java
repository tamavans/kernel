package es.gossan.kernel.app.ra.tarificacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.BolsasMKRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BolsasMKRABusiness extends AdapterBasicBusiness<BolsasMKRADTO, BolsasMKRAMapper> implements IBolsasMKRABusiness {

    private static final long serialVersionUID = 7844608810788936278L;

    @Override
    public void init() {
        // No hacemos nada
    }
}