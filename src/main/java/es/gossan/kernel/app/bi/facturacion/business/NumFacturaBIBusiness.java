package es.gossan.kernel.app.bi.facturacion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.NumFacturaBIMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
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
        if (StringUtils.isBlank(dto.getAnyo())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
        }

        if (dto.getNumFactura() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
        }
    }

    @Override
    protected void beforeCreate(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAnyo() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, "anyo");

        if (dto.getNumFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, "numFactura");
    }

    @Override
    protected void beforeModify(NumFacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAnyo() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, "numFactura");

        if (dto.getNumFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, "anyo");

        validate(dto);
    }
}