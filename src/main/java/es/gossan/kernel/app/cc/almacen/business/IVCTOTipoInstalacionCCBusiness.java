package es.gossan.kernel.app.cc.almacen.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.cc.almacen.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.common.dto.app.cc.almacen.IVCTOTipoInstalacionCCDTO;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOTipoInstalacionCCBusiness extends AdapterBasicBusiness<IVCTOTipoInstalacionCCDTO, IVCTOTipoInstalacionCCMapper>
        implements IIVCTOTipoInstalacionCCBusiness {

    private static final long serialVersionUID = -8004490215660352560L;

    @Override
    public void init() {
        // No hacemos nada
    }
}
