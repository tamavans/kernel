package es.gossan.kernel.app.re.informes.business;

import java.sql.Connection;
import java.util.List;

import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;

public interface IReportingParser {

    List<FieldItemDTO> parserData() throws ReportingException;

    List<FieldItemDTO> parserControl() throws ReportingException;

    byte[] generar(Connection conn, TipoReportingEnum tipo, List<FieldItemDTO> params) throws ReportingException;

    String parserQuery() throws ReportingException;
}
