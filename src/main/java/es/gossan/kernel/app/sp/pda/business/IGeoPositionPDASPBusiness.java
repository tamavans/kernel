package es.gossan.kernel.app.sp.pda.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;
import es.gossan.kernel.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IGeoPositionPDASPBusiness extends IBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException;
}
