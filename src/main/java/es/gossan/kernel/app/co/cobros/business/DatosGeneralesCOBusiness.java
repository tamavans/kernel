package es.gossan.kernel.app.co.cobros.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.DatosGeneralesCODTO;
import es.gossan.kernel.app.co.cobros.mapper.DatosGeneralesCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DatosGeneralesCOBusiness extends AdapterBasicBusiness<DatosGeneralesCODTO, DatosGeneralesCOMapper> implements IDatosGeneralesCOBusiness {

    private static final long serialVersionUID = 1041122238479333431L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    @Autowired(required = true)
    public void setDao(DatosGeneralesCOMapper datosGeneralesCODAO) {
        super.setDao(datosGeneralesCODAO);
    }

    @Override
    public DatosGeneralesCODTO obtenerDatos() throws BusinessException, ApiException {
        try {
            List<DatosGeneralesCODTO> l = this.find(null);
            if (l != null && !l.isEmpty()) {
                return l.get(0);
            }
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return null;
    }

}