package es.gossan.kernel.app.re.informes.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.re.informes.LogReportDTO;

public interface LogReportingMapper {

    void trace(LogReportDTO dto) throws SQLException, GossanMapperException;
}
