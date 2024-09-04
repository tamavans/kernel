package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.kernel.app.bi.facturacion.mapper.FacturaConceptoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;

/**
 * 
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaConceptoBIBusiness extends IBasicBusiness<FacturaConceptoBIDTO, FacturaConceptoBIMapper> {

    void modificarConcepto(FacturaConceptoBIDTO dto) throws RuleException, BusinessException;
}