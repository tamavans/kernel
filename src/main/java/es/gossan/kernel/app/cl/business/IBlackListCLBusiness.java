package es.gossan.kernel.app.cl.business;

import java.util.List;

import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.kernel.app.cl.mapper.BlackListCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IBlackListCLBusiness extends IBasicBusiness<BlackListCLDTO, BlackListCLMapper> {

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException;
}
