package es.gossan.kernel.app.co.cobros.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;

public interface IRedSysBusiness {

    PayDTO genPayWithSign(FacturaBIDTO factura) throws RuleException, BusinessException, ApiException;

    void sendPayEmailSms(CarteraCODTO cartera) throws RuleException, BusinessException, ApiException;

    CarteraCODTO processPaySign(RedSysResponseDTO dto) throws RuleException, BusinessException, ApiException;

    PayDTO genCreateReferenceWithSign(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException;

    void deleteReference(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException;

    void sendCharge(CarteraCODTO cartera) throws RuleException, BusinessException, ApiException;

    PayDTO genPayWithSign(FacturaBIDTO f, boolean forBizum) throws RuleException, BusinessException, ApiException;

}
