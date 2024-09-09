package es.gossan.kernel.app.co.cajas.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;
import es.gossan.kernel.app.co.cajas.mapper.ArqueosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ArqueosCOBusiness extends AdapterBasicBusiness<ArqueosCODTO, ArqueosCOMapper> implements IArqueosCOBusiness {

    private static final long serialVersionUID = 5695417577274722621L;

    @Override
    public void init() {
        // No hacemos nada
    }

    public List<ArqueosCODTO> obtenerMonedasArqueo() throws BusinessException {
        try {
            return getDao().obtenerMonedasArqueo();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}