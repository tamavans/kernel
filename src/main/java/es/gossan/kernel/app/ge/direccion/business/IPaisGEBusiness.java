package es.gossan.kernel.app.ge.direccion.business;

import java.util.List;

import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.kernel.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPaisGEBusiness extends IBasicBusiness<PaisGEDTO, PaisGEMapper> {

    List<PaisGEDTO> obtenerPaisDefault() throws BusinessException;

}
