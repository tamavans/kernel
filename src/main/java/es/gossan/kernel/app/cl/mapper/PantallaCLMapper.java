package es.gossan.kernel.app.cl.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PantallaCLMapper extends BaseMapperInterface<PantallaCLDTO> {

    void updateToDelPantallas(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAcciones(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAsistente(PantallaCLDTO dto) throws SQLException, GossanMapperException;
}
