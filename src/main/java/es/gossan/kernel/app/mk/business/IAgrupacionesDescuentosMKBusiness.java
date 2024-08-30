package es.gossan.kernel.app.mk.business;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.kernel.app.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAgrupacionesDescuentosMKBusiness extends IBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException;

    void persistirRelacion(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException, ApiException;
}
