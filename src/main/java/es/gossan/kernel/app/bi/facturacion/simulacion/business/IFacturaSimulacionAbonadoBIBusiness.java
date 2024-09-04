package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionAbonadoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionAbonadoBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionAbonadoBIBusiness extends IBasicBusiness<FacturaSimulacionAbonadoBIDTO, FacturaSimulacionAbonadoBIMapper> {

    /**
     * Borra todas las facturas simulacion abonados
     * 
     * @return
     * @throws BusinessException
     */
    int deleteAll() throws BusinessException;
}