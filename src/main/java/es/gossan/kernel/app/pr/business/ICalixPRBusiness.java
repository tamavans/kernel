package es.gossan.kernel.app.pr.business;

import java.util.List;

import es.gossan.common.dto.app.pr.CalixPRDTO;
import es.gossan.kernel.app.pr.mapper.CalixPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ICalixPRBusiness extends IBasicBusiness<CalixPRDTO, CalixPRMapper> {

    List<CalixPRDTO> findByLocalidad(long localidad) throws BusinessException;
}
