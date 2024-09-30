package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PenalizacionCCMapper extends BaseMapperInterface<PenalizacionCCDTO> {

    Long exists(PenalizacionCCDTO dto) throws SQLException, GossanMapperException;
}
