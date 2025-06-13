package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ModosTrabajoVFMapper extends BaseMapperInterface<ModoTrabajoVFDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    ModoTrabajoVFDTO getLast(ModoTrabajoVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    ModoTrabajoVFDTO getFirst(ModoTrabajoVFDTO dto) throws GossanMapperException, SQLException;
}
