package es.gossan.kernel.app.co.cobros.business;

import java.text.DecimalFormat;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.PayLogCODTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.co.cobros.mapper.PayLogCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PayLogCOBusiness extends AdapterBasicBusiness<PayLogCODTO, PayLogCOMapper> implements IPayLogCOBusiness {

    private static final long serialVersionUID = -2655721625918217672L;

    @Override
    @Autowired(required = true)
    public void setDao(PayLogCOMapper payLogCODAO) {
        super.setDao(payLogCODAO);
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public Long estado(PayLogCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().estado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public String newOrder() throws BusinessException {
        try {
            Long id = getDao().newOrder();
            return new DecimalFormat("000000000000").format(id);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public PayLogCODTO getByOrder(PayLogCODTO dto) throws BusinessException {
        try {
            if (dto == null || StringUtils.isBlank(dto.getTxtOrder())) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
            }
            return getDao().getByOrder(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(PayLogCODTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtOrder()) || dto.getIndEjecutado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

    }

    @Override
    protected void beforeCreate(PayLogCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto == null || (dto.getCodCartera() == null && dto.getCodCliente() == null)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }
}