package es.gossan.kernel.app.it.verifactu.business;

import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.ModosTrabajoVFMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IModosTrabajoVFBusiness extends IBasicBusiness<ModoTrabajoVFDTO, ModosTrabajoVFMapper> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    ModoTrabajoVFDTO getLast(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException;

}