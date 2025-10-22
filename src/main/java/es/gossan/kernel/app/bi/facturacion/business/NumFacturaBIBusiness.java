package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.NumFacturaBIMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NumFacturaBIBusiness extends AdapterBasicBusiness<NumFacturaBIDTO, NumFacturaBIDTO, NumFacturaBIMapper>
        implements INumFacturaBIBusiness {

    private static final long serialVersionUID = -9113290243482175267L;

    @Override
    public void init() {
        // No hacemos nada.
    }

    private void validate(NumFacturaBIDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getAnyo()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_ANYO);

        if (StringUtils.isBlank(dto.getMes()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_MES);

        if (dto.getNumFactura() == null)
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_NUMFACTURA);
    }

    @Override
    protected void beforeCreate(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);

        validate(dto);
    }

    @Override
    protected void beforeDelete(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (StringUtils.isBlank(dto.getAnyo()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_ANYO);

        if (StringUtils.isBlank(dto.getMes()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_MES);
    }

    @Override
    protected void beforeModify(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    public NumFacturaBIDTO findByIdForUpdate(NumFacturaBIDTO dto) throws BusinessException, ApiException, RuleException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

            if (dto.getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);

            if (StringUtils.isBlank(dto.getAnyo()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_ANYO);

            if (StringUtils.isBlank(dto.getMes()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_MES);

            return getDao().findByIdForUpdate(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeFindById(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFindById(dto);

        if (StringUtils.isBlank(dto.getAnyo()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_ANYO);

        if (StringUtils.isBlank(dto.getMes()))
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_FACTURA_FIELD_MES);
    }
}