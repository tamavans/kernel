package es.gossan.kernel.app.bi.facturacion.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaAbonadoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaAbonadoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaAbonadoBIBusiness extends AdapterBasicBusiness<FacturaAbonadoBIDTO, FacturaAbonadoBIMapper> implements IFacturaAbonadoBIBusiness {

    private static final long serialVersionUID = 511723823421987107L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(FacturaAbonadoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_ABONADO_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_ABONADO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura");

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_ABONADO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.id");
    }
}