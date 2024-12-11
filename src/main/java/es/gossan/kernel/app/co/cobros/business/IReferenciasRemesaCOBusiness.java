package es.gossan.kernel.app.co.cobros.business;

import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.kernel.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IReferenciasRemesaCOBusiness extends IBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper> {

    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException;

    String generaRefRemesa(ReferenciasRemesaCODTO dto);

    int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;

    void establecerMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException;

    void actualizaMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException;
}
