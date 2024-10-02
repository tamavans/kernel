package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ServiciosMKMapper extends BaseMapperInterface<ServiciosMKDTO> {

    List<String> obtenerPaquetes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws SQLException, GossanMapperException;
}
