package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.kernel.app.bi.facturacion.mapper.DatosGeneralesBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDatosGeneralesBIBusiness extends IBasicBusiness<DatosGeneralesBIDTO, DatosGeneralesBIMapper> {

    public DatosGeneralesBIDTO obtenerDatosGenerales() throws BusinessException;
}