package es.gossan.kernel.app.ra.llamadas.business;

import es.gossan.kernel.app.ra.llamadas.mapper.AcumuladoRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAcumuladoRABusiness extends IBasicBusiness<AcumuladoRADTO, AcumuladoRAMapper> {

    /**
     * Acualiza los datos del abonado en el cambio de cliente no llamar directamente, llamar desde AbonadoCCBusieness
     * 
     * @param dto
     * @throws BusinessException
     */
    void cambiarAbonadoCliente(AcumuladoRADTO dto) throws BusinessException;
}