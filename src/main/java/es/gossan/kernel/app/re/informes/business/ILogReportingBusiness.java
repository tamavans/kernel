package es.gossan.kernel.app.re.informes.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.re.informes.LogReportDTO;

public interface ILogReportingBusiness {

    void addTrace(LogReportDTO dto) throws BusinessException;
}
