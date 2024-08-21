package es.gossan.kernel.app.cc.clientes.business;

import java.util.List;

import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.kernel.app.cc.clientes.mapper.DireccionClienteCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IDireccionClienteCCBusiness extends IBasicBusiness<DireccionClienteCCDTO, DireccionClienteCCMapper> {

    List<Long> existeDireccion(DireccionClienteCCDTO dto) throws BusinessException, RuleException;
}