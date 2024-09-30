package es.gossan.kernel.app.cc.abonados.business;

import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPenalizacionCCBusiness extends IBasicBusiness<PenalizacionCCDTO, PenalizacionCCMapper> {

    boolean enUso(PenalizacionCCDTO dto) throws BusinessException;
}
