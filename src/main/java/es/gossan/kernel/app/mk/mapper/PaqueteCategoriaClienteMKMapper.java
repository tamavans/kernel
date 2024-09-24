package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaqueteCategoriaClienteMKMapper extends BaseMapperInterface<PaqueteCategoriaClienteMKDTO> {

    public Long exists(PaqueteCategoriaClienteMKDTO dto) throws SQLException, GossanMapperException;
}
