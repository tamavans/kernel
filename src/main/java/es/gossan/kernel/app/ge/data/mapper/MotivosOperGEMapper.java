package es.gossan.kernel.app.ge.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface MotivosOperGEMapper extends BaseMapperInterface<MotivosOperGEDTO> {

    Long exists(MotivosOperGEDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(MotivosOperGEDTO dto) throws GossanMapperException, SQLException;
}