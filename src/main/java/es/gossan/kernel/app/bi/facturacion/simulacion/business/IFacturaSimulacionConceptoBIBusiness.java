package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionConceptoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionConceptoBIBusiness extends IBasicBusiness<FacturaSimulacionConceptoBIDTO, FacturaSimulacionConceptoBIMapper> {

    /**
     * Borra todas las facturas simulacion conceptos
     * 
     * @return
     * @throws BusinessException
     */
    int deleteAll() throws BusinessException;
}