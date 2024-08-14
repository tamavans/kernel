package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AsignacionesSPMapper extends BaseMapperInterface<AsignacionesSPDTO> {

    Integer exists(AsignacionesSPDTO criteria) throws GossanMapperException, SQLException;

    List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws GossanMapperException, SQLException;

    List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoAccionAsistente(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoIncidenciaAsistente(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoPlanIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoGeoPosition(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoPaqueteIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;
}
