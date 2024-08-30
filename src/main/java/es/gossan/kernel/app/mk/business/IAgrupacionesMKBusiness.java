package es.gossan.kernel.app.mk.business;

import java.util.List;
import java.util.Map;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.kernel.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAgrupacionesMKBusiness extends IBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> {

    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException;

    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException;

    void aplicarModificaciones(AgrupacionesMKDTO dto, List<AgrupacionesDescuentosMKDTO> eliminar)
            throws BusinessException, RuleException, ApiException;

    Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException;
}
