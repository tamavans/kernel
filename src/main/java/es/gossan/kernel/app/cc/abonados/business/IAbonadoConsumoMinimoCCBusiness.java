package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import es.gossan.kernel.app.cc.abonados.mapper.AbonadoConsumoMinimoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadoConsumoMinimoCCBusiness extends IBasicBusiness<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper> {

    List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException;

}