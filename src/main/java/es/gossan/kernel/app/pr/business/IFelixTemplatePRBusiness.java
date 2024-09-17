package es.gossan.kernel.app.pr.business;

import java.util.List;

import es.gossan.kernel.app.pr.mapper.FelixTemplatePRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;

public interface IFelixTemplatePRBusiness extends IBasicBusiness<FelixTemplatePRDTO, FelixTemplatePRMapper> {

    void saveAll(List<FelixTemplatePRDTO> dto) throws BusinessException, RuleException;
}
