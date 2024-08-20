package es.gossan.kernel.app.cc.almacen.business;

import java.util.List;

import es.gossan.kernel.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;

public interface IIVAlmacenCCBusiness extends IBasicBusiness<IVAlmacenCCDTO, IVAlmacenCCMapper> {
    List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws BusinessException, ApiException;
}
