package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.CatImpositivaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;

public interface ICatImpositivaBIBusiness extends IBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> {

    final long EXENTO_IVA = 2;
}
