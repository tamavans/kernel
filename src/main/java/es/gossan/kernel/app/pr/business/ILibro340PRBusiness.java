package es.gossan.kernel.app.pr.business;

import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;
import es.gossan.kernel.app.pr.mapper.Libro340PRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ILibro340PRBusiness extends IBasicBusiness<Libro340PRDTO, Libro340PRMapper> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException;
}
