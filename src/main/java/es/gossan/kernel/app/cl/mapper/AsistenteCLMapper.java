package es.gossan.kernel.app.cl.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AsistenteCLMapper extends BaseMapperInterface<AsistenteCLDTO> {

    List<AsistenteCLDTO> nombreUnico(AsistenteCLDTO dto) throws SQLException, GossanMapperException;

    void actualizarPantallaInicio(AsistenteCLDTO dto) throws SQLException, GossanMapperException;
}
