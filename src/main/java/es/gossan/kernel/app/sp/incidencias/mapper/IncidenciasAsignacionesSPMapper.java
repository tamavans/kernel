package es.gossan.kernel.app.sp.incidencias.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IncidenciasAsignacionesSPMapper extends BaseMapperInterface<IncidenciasAsignacionesSPDTO> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    void deleteIncidencia(long id) throws GossanMapperException, SQLException;
}