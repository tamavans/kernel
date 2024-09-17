package es.gossan.kernel.app.ge.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ge.OperacionesLogGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface OperacionesLogGEMapper extends BaseMapperInterface<OperacionesLogGEDTO> {

    void createOp(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;

    int updateOneMore(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;
}
