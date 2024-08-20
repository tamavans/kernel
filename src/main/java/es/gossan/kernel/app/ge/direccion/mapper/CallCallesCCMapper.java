package es.gossan.kernel.app.ge.direccion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ge.direccion.CallCallesCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CallCallesCCMapper extends BaseMapperInterface<CallCallesCCDTO> {

    Long nombreUnico(CallCallesCCDTO dto) throws SQLException, GossanMapperException;
}