package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IViewFacturaBIBusiness extends IBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException, ApiException;
}
