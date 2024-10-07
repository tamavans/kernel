package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaquetesMKMapper extends BaseMapperInterface<PaquetesMKDTO> {

    Long comprobarPaqueteEnUso(PaquetesMKDTO dto) throws SQLException, GossanMapperException;

    List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws SQLException, GossanMapperException;
}
