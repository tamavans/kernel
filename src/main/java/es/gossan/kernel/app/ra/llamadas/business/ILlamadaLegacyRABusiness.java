package es.gossan.kernel.app.ra.llamadas.business;

import java.util.List;

import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ILlamadaLegacyRABusiness {

    List<LlamadaRADTO> search(LlamadaRADTO dto) throws BusinessException, RuleException, ApiException;
}