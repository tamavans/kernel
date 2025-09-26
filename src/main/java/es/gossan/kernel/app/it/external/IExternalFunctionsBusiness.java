package es.gossan.kernel.app.it.external;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.core.StreamDTO;

public interface IExternalFunctionsBusiness {

    void init();

    boolean isActive();

    StreamDTO generarRecibo(long numFactInterno, String numFactura) throws BusinessException;

}