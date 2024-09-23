package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface RangoComisionesMKMapper extends BaseMapperInterface<RangoComisionesMKDTO> {

    Integer exists(RangoComisionesMKDTO dto) throws SQLException, GossanMapperException;
}