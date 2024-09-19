package es.gossan.kernel.app.cl.business;

import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;
import es.gossan.kernel.app.cl.mapper.PantallaCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IPantallaCLBusiness extends IBasicBusiness<PantallaCLDTO, PantallaCLMapper> {

    void deleteAll(Long codAsistente) throws RuleException, BusinessException, ApiException;
}
