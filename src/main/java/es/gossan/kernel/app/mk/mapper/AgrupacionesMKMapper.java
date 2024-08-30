package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AgrupacionesMKMapper extends BaseMapperInterface<AgrupacionesMKDTO> {

    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;

    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}
