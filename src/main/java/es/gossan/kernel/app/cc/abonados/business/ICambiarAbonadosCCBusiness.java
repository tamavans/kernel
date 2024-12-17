package es.gossan.kernel.app.cc.abonados.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICambiarAbonadosCCBusiness extends Serializable {

    void cambiarAbonadoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void cambiarAbonadoCliente(List<AbonadosCCDTO> listDto) throws BusinessException, RuleException, ApiException;
}
