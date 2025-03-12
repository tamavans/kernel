package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.ValidateCIFNIF;
import es.gossan.kernel.app.co.cobros.mapper.FormasPagoCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FormasPagoCOBusiness extends AdapterBasicBusiness<FormaPagoCODTO, FormasPagoCOMapper> implements IFormasPagoCOBusiness {

    private static final long serialVersionUID = -7134277375246350528L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(FormaPagoCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION && dto.getIndTipo() != FormaPagoEnum.DEFECTO) {
            dto.setCodN19(FormaPagoCOCodN19Enum.NO_ES_N19);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_NOMBRE));
        }

        if (dto.getCodN19() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_COD_N19));
        }

        if (dto.getIndPagoCobrado() == null) {
            dto.setIndPagoCobrado(1);
        }
        if (dto.getCodBancoN19() == null) {
            dto.setCodBancoN19(0);
        }
        if (dto.getCodOficinaN19() == null) {
            dto.setCodOficinaN19(0);
        }
        if (dto.getIndTipo() == null) {
            dto.setIndTipo(FormaPagoEnum.DEFECTO);
        }

        if (dto.getCodN19().getValue() > 0 && (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));

        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA && StringUtils.isBlank(dto.getCodCCCCobro())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_IBAN_TRANSFERENCIA));
        }
    }

    @Override
    protected void beforeDelete(FormaPagoCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(FormaPagoCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);

        if (dto.getIndTipo() == null) {
            dto.setIndTipo(FormaPagoEnum.DEFECTO);
        }

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION && dto.getIndTipo() != FormaPagoEnum.DEFECTO) {
            dto.setCodN19(FormaPagoCOCodN19Enum.NO_ES_N19);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_NOMBRE));
        }

        if (dto.getCodN19() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_COD_N19));
        }

        if (dto.getCodN19().getValue() > 0 && (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));

        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA && StringUtils.isBlank(dto.getCodCCCCobro())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_IBAN_TRANSFERENCIA));
        }
    }

    private void validate(FormaPagoCODTO dto) throws RuleException {
        if (dto.getIndTipo() == FormaPagoEnum.DEFECTO || dto.getIndTipo() == FormaPagoEnum.DOMICILIACION) {

            if (!validateIBAN(dto.getCodCCCCobro())) {
                throw new RuleException(utilsMessages.getMessage( //
                        FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID, //
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.FORMA_PAGO_FIELD_CCC)));
            }

            if (!validateIndFiscal(dto.getIndFiscal())) {
                throw new RuleException(utilsMessages.getMessage( //
                        FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID, //
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_IND_FISCAL)));
            }

            if (!StringUtils.isBlank(dto.getIndFiscalAlter()) && !validateIndFiscal(dto.getIndFiscalAlter())) {
                throw new RuleException(utilsMessages.getMessage( //
                        FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID, //
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_IND_FISCAL_ALTER)));
            }
        }

        if (Objects.equals(dto.getIndTipo(), FormaPagoEnum.TRANSFERENCIA.getValue()) && !validateIBAN(dto.getCodCCCCobro())) {
            throw new RuleException(utilsMessages.getMessage( //
                    FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID, //
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.FORMA_PAGO_FIELD_TRANSFERENCIA_IBAN)));
        }
    }

    private boolean validateIndFiscal(String indFiscal) {
        indFiscal = UtilsEnum.cleanSpacesAndDashes(indFiscal);

        return (ValidateCIFNIF.instance.validateNIF(indFiscal) || //
                ValidateCIFNIF.instance.validateCIF(indFiscal) || //
                ValidateCIFNIF.instance.validateNIE(indFiscal));
    }

    private boolean validateIBAN(String iban) {
        return IbanUtil.isValid(iban);
    }
}