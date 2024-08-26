package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.Date;

import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.VigenciaImportesRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IVigenciaImportesRABusiness extends IBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper> {

    Date findExportar(VigenciaImportesRADTO dto) throws BusinessException;
}