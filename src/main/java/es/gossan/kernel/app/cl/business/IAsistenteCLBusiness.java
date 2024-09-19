package es.gossan.kernel.app.cl.business;

import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;
import es.gossan.kernel.app.cl.mapper.AsistenteCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IAsistenteCLBusiness extends IBasicBusiness<AsistenteCLDTO, AsistenteCLMapper> {

    void actualizarPantallaInicio(AsistenteCLDTO dto) throws BusinessException;
}
