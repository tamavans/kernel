package es.gossan.kernel.app.cc.almacen.business;

import java.util.List;

import es.gossan.kernel.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;

public interface IIVArticulosCCBusiness extends IBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> {

    List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException;

    IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException;

    List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException, ApiException;

    IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException, ApiException;
}
