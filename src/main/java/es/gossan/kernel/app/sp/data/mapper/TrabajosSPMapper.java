package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface TrabajosSPMapper extends BaseMapperInterface<TrabajosSPDTO> {

    Integer exists(TrabajosSPDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(TrabajosSPDTO criteria) throws GossanMapperException, SQLException;
}
