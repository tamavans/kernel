package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AsignacionesUsuariosSPMapper extends BaseMapperInterface<AsignacionesUsuariosSPDTO> {
    Integer exists(AsignacionesUsuariosSPDTO criteria) throws GossanMapperException, SQLException;
}