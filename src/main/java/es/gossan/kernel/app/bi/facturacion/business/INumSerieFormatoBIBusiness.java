package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.model.bi.facturacion.NumSerieFormatoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieFormatoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface INumSerieFormatoBIBusiness extends IBasicBusiness<NumSerieFormatoBIDTO, NumSerieFormatoBIMapper> {

    String getNumSerieFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

}
