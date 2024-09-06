package es.gossan.kernel.app.ra.llamadas.business;

import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.BolsasMinutosRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IBolsasMinutosRABusiness extends IBasicBusiness<BolsasMinutosRADTO, BolsasMinutosRAMapper> {

    void cambiarAbonadoCliente(BolsasMinutosRADTO bolsa) throws BusinessException;
}