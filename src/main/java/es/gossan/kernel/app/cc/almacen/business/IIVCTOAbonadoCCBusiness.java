package es.gossan.kernel.app.cc.almacen.business;

import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOAbonadoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IIVCTOAbonadoCCBusiness extends IBasicBusiness<IVCTOAbonadoCCDTO, IVCTOAbonadoCCMapper> {

    void baja(IVCTOAbonadoCCDTO dto) throws BusinessException, ApiException;

    void saveAll(List<IVCTOAbonadoCCDTO> list) throws RuleException, BusinessException, ApiException;
}
