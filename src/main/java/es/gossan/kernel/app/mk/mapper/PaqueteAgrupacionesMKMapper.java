package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaqueteAgrupacionesMKMapper extends BaseMapperInterface<PaqueteAgrupacionesMKDTO> {
    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}
