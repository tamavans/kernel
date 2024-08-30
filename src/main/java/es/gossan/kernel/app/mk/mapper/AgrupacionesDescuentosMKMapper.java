package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AgrupacionesDescuentosMKMapper extends BaseMapperInterface<AgrupacionesDescuentosMKDTO> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws SQLException, GossanMapperException;
}
