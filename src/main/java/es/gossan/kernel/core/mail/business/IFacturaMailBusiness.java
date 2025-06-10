package es.gossan.kernel.core.mail.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.mail.dto.FacturaMailLogDTO;

public interface IFacturaMailBusiness {

    void sendMail(OrigenPeticionEnum origenPeticion, FacturaBIDTO factura)
            throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException;

    void sendMail(OrigenPeticionEnum origenPeticion, FacturaBIDTO factura, String emailNotificacion)
            throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException;

    void sendMail(OrigenPeticionEnum origenPeticion, String xmlProfesoImpresion, Long codPeriodo, Long codImpresion, Long codFormaPago,
            String fileNameFactura, String emailNotificacion)
            throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException;

    float getPercentageSent();

    void stopShipping();

    /**
     * @return <code>true</code> si está activo un envío masivo y <code>false</code> en caso contrario.
     */
    boolean isSending();

    List<FacturaMailLogDTO> getLog();
}
