package es.gossan.kernel.app.pr.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.pr.CalixPRDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CalixPRMapper extends BaseMapperInterface<CalixPRDTO> {

    List<CalixPRDTO> findByLocalidad(CalixPRDTO dto) throws SQLException, GossanMapperException;
}
