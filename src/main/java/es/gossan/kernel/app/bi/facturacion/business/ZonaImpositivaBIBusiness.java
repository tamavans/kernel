package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ZonaImpositivaBIBusiness extends AdapterBasicBusiness<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper> implements IZonaImpositivaBIBusiness {

    private static final long serialVersionUID = 416447536903315950L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws BusinessException {
        try {
            return getDao().obtenerZonaImpositivaDefault();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}