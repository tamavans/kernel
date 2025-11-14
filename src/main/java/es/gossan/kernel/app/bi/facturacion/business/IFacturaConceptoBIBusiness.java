package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaConceptoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IFacturaConceptoBIBusiness extends IBasicBusiness<FacturaConceptoBIDTO, FacturaConceptoBIMapper> {

    /**
     * Actualiza el concepto y permite modificar el IndOrden.
     */
    void modificarConcepto(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException;
}