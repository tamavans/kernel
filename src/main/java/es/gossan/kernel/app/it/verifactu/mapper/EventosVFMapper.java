package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface EventosVFMapper extends BaseMapperInterface<EventoVFDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    EventoVFDTO getLast(EventoVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La primera configuración realizada.
     */
    EventoVFDTO getFirst(EventoVFDTO dto) throws GossanMapperException, SQLException;
}
