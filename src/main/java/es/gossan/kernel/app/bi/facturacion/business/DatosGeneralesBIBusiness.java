package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.DatosGeneralesBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DatosGeneralesBIBusiness extends AdapterBasicBusiness<DatosGeneralesBIDTO, DatosGeneralesBIMapper> implements IDatosGeneralesBIBusiness {

    private static final long serialVersionUID = -4938009300446890124L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public DatosGeneralesBIDTO obtenerDatosGenerales() throws BusinessException {
        DatosGeneralesBIDTO dato = null;
        List<DatosGeneralesBIDTO> list = null;
        try {
            list = getDao().getAll();
            if (list != null && !list.isEmpty()) {
                dato = list.get(0);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return dato;
    }
}