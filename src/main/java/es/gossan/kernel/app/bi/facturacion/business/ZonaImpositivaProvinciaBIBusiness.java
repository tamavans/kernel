package es.gossan.kernel.app.bi.facturacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaProvinciaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaProvinciaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ZonaImpositivaProvinciaBIBusiness extends AdapterBasicBusiness<ZonaImpositivaProvinciaBIDTO, ZonaImpositivaProvinciaBIMapper>
        implements IZonaImpositivaProvinciaBIBusiness {

    private static final long serialVersionUID = 7358646363450567754L;

    @Override
    public void init() {
        // No hacemos nada
    }
}