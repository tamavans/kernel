package es.gossan.kernel.app.us.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.us.UsuarioUSDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface UsuariosUSMapper extends BaseMapperInterface<UsuarioUSDTO> {

    public Long exists(UsuarioUSDTO dto) throws SQLException, GossanMapperException;

}
