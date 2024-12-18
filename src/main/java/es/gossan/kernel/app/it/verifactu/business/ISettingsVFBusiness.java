package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.SettingsVFMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISettingsVFBusiness extends IBasicBusiness<SettingVFDTO, SettingsVFMapper> {

    /**
     * @return Los CIF que tienen aplicados alguna configuración.
     */
    List<SettingVFDTO> getDistinctIdEmisorFactura() throws BusinessException, RuleException, ApiException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    SettingVFDTO getLast(SettingVFDTO dto) throws BusinessException, RuleException, ApiException;

}