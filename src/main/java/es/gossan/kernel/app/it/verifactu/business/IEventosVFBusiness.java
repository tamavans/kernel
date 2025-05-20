package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.it.verifactu.EventoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface IEventosVFBusiness extends IBasicBusiness<EventoVFDTO, EventoVFCriteriaDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return El último registro existente, {@code null} si no existe registros.
     */
    @Nullable
    EventoVFDTO getLast(EventoVFDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return El primer registro existente, {@code null} si no existe registros.
     */
    @Nullable
    EventoVFDTO getFirst(EventoVFDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * @return Listado de eventos para incluir en el resumen de eventos de Verifactu.
     */
    List<EventoVFDTO> getEventosResumen(EventoVFDTO dto) throws GossanMapperException, SQLException, BusinessException;
}