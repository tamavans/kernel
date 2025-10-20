package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionConceptoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaSimulacionConceptoBIBusiness extends AdapterBasicBusiness<FacturaSimulacionConceptoBIDTO, FacturaSimulacionConceptoBIMapper>
        implements IFacturaSimulacionConceptoBIBusiness {

    private static final long serialVersionUID = 5034525914038331132L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(FacturaSimulacionConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_SIMULACION_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_SIMULACION_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura");

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_SIMULACION_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.id");
    }

    @Override
    public int deleteAll() throws BusinessException {
        try {
            return getDao().deleteAll();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}