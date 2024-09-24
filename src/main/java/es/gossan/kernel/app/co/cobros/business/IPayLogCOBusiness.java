package es.gossan.kernel.app.co.cobros.business;

import es.gossan.kernel.app.co.cobros.mapper.PayLogCOMapper;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IPayLogCOBusiness extends IBasicBusiness<PayLogCODTO, PayLogCOMapper> {

    Long estado(PayLogCODTO dto) throws BusinessException;

    String newOrder() throws BusinessException;

    PayLogCODTO getByOrder(PayLogCODTO dto) throws BusinessException;

}