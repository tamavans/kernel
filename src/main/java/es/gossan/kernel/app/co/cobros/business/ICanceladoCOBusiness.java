package es.gossan.kernel.app.co.cobros.business;

import java.util.List;

import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.kernel.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICanceladoCOBusiness extends IBasicBusiness<CanceladoCODTO, CanceladoCOMapper> {

    /**
     * Devuelve la suma total de la deuda cancelada.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     * @throws ApiException
     */
    Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException, ApiException;

    List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException, ApiException;

    void updateCambioFactura(CanceladoCODTO dto) throws BusinessException, ApiException;

    Long obtenerNumEjecucion() throws BusinessException;
}