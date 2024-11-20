package es.gossan.kernel.system.communication.sms.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IProveedorSMS {

    List<String> consultaCreditos() throws BusinessException, RuleException;

    void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException;
}
