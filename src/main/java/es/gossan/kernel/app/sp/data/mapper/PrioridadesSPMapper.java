package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PrioridadesSPMapper extends BaseMapperInterface<PrioridadesSPDTO> {

    Integer exists(PrioridadesSPDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(PrioridadesSPDTO criteria) throws GossanMapperException, SQLException;
}
