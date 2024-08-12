package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface EstadosSPMapper extends BaseMapperInterface<EstadosSPDTO> {

    Integer exists(EstadosSPDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(EstadosSPDTO criteria) throws GossanMapperException, SQLException;
}
