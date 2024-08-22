package es.gossan.kernel.app.cc.abonados.business;

import es.gossan.common.dto.app.cc.abonados.AbonadoGolixVoipCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoGolixVoipCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAbonadoGolixVoipCCBusiness extends IBasicBusiness<AbonadoGolixVoipCCDTO, AbonadoGolixVoipCCMapper> {

    void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException, ApiException;

    void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

}