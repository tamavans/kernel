package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PenalizacionAbonadoCCMapper extends BaseMapperInterface<PenalizacionAbonadoCCDTO> {

    Long exists(PenalizacionAbonadoCCDTO dto) throws SQLException, GossanMapperException;
}
