package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface TiposSPMapper extends BaseMapperInterface<TiposSPDTO> {

    Integer exists(TiposSPDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(TiposSPDTO criteria) throws GossanMapperException, SQLException;
}
