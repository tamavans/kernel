package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IZonaImpositivaBIBusiness extends IBasicBusiness<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper> {

    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws BusinessException;
}