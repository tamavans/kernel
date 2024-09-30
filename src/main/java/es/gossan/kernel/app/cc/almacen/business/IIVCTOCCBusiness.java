package es.gossan.kernel.app.cc.almacen.business;

import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IIVCTOCCBusiness extends IBasicBusiness<IVCTOCCDTO, IVCTOCCMapper> {

    Integer equiposDisponibles() throws BusinessException;

    List<IVCTOCCDTO> findAvailable(IVCTOCCDTO filter) throws BusinessException;
}
