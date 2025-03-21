package es.gossan.kernel.app.it.verifactu.business;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISettingsVFBusiness {

    void persistir(SettingVFDTO dto) throws RuleException, BusinessException, ApiException;

    SettingVFDTO recuperar() throws RuleException, BusinessException, ApiException;

}