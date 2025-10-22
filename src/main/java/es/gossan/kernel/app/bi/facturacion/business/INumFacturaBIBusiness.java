package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface INumFacturaBIBusiness extends IBasicBusiness<NumFacturaBIDTO, NumFacturaBIDTO> {

    NumFacturaBIDTO findByIdForUpdate(NumFacturaBIDTO dto) throws BusinessException, ApiException, RuleException;

}