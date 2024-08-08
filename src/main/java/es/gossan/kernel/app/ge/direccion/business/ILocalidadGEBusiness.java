package es.gossan.kernel.app.ge.direccion.business;

import java.util.List;

import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.kernel.app.ge.direccion.mapper.LocalidadGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ILocalidadGEBusiness extends IBasicBusiness<LocalidadGEDTO, LocalidadGEMapper> {

    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO dto) throws BusinessException;

}
