package es.gossan.kernel.app.pr.business;

import es.gossan.kernel.app.pr.mapper.SIILogManualPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * 
 * @author jmsanchez
 *
 */
public interface ISIILogManualPRBusiness extends IBasicBusiness<SIILogManualPRDTO, SIILogManualPRMapper> {

    StreamDTO recoverFile(SIILogManualPRDTO dto) throws RuleException, BusinessException, ApiException;

}