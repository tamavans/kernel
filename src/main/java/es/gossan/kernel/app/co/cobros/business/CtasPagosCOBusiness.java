package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.CtasPagosCODTO;
import es.gossan.kernel.app.co.cobros.mapper.CtasPagosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CtasPagosCOBusiness extends AdapterBasicBusiness<CtasPagosCODTO, CtasPagosCOMapper> implements ICtasPagosCOBusiness {

    private static final long serialVersionUID = 6512983150363965172L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CtasPagosCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);

        if (existsId(dto) > 0)
            throw new RuleException(ClassIdEnum.CLASS_CTASPAGOS_CO_BUSINESS, GenericErrorEnum.ERROR_0013);

        CtasPagosCODTO tmp = new CtasPagosCODTO();
        tmp.setName(dto.getName());

        if (existsName(tmp) > 0)
            throw new RuleException(ClassIdEnum.CLASS_CTASPAGOS_CO_BUSINESS, GenericErrorEnum.ERROR_0013);
    }

    @Override
    protected void beforeModify(CtasPagosCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);

        if (existsName(dto) > 0)
            throw new RuleException(ClassIdEnum.CLASS_CTASPAGOS_CO_BUSINESS, GenericErrorEnum.ERROR_0013);
    }

    private void validate(CtasPagosCODTO dto) throws RuleException {
        if (dto.getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_CTASPAGOS_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CTAS_PAGOS_FIELD_ID);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_CTASPAGOS_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CTAS_PAGOS_FIELD_NAME);

        afterValidate(dto);
    }

    private void afterValidate(CtasPagosCODTO dto) {
        dto.setName(StringUtils.trim(dto.getName()));
    }

    private Long existsName(CtasPagosCODTO dto) throws BusinessException {
        try {
            return getDao().existsName(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private Long existsId(CtasPagosCODTO dto) throws BusinessException {
        try {
            return getDao().existsId(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}