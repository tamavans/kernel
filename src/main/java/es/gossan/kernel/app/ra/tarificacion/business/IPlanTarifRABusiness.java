package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.PlanTarifRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPlanTarifRABusiness extends IBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> {

    byte[] exportarPlanTarifarioToByteArray(PlanTarifRADTO dto) throws BusinessException, ApiException;

    List<PlanTarifExportDTO> exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException, ApiException;
}