package es.gossan.kernel.app.co.cobros.devoluciones.business;

import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ILecturaDevolucionesFactoryMethod {

    ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException, ApiException;
}
