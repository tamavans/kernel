package es.gossan.kernel.app.re.informes.business;

import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IReportingBusiness {

    ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException, ApiException;

    StreamDTO generarInforme(ReportingDTO dto) throws BusinessException, RuleException, ApiException;

    StreamDTO generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException, ApiException;
}
