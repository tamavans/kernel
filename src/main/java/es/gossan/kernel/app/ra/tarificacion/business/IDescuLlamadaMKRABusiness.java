package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IDescuLlamadaMKRABusiness extends IBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> {

    List<String> obtenerPrefijos() throws BusinessException;
}