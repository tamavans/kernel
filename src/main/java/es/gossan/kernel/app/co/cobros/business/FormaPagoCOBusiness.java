package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.ValidateCCCIBAN;
import es.gossan.common.utils.validate.ValidateCIFNIF;
import es.gossan.kernel.app.co.cobros.mapper.FormaPagoCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FormaPagoCOBusiness extends AdapterBasicBusiness<FormaPagoCODTO, FormaPagoCOMapper> implements IFormaPagoCOBusiness {

    private static final long serialVersionUID = -7134277375246350528L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(FormaPagoCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION.getValue() && dto.getIndTipo() != FormaPagoEnum.DEFECTO.getValue()) {
            dto.setCodN19(0);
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
            dto.setIndTipo(0);
        }

        if (dto.getCodN19().longValue() > 0 && (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));

        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getValue() && StringUtils.isBlank(dto.getCodCCCCobro())) {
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
            dto.setIndTipo(0);
        }

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION.getValue() && dto.getIndTipo() != FormaPagoEnum.DEFECTO.getValue()) {
            dto.setCodN19(0);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_NOMBRE));
        }

        if (dto.getCodN19() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_COD_N19));
        }

        if (dto.getCodN19().longValue() > 0 && (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));

        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getValue() && StringUtils.isBlank(dto.getCodCCCCobro())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_IBAN_TRANSFERENCIA));
        }
    }

    private void validate(FormaPagoCODTO dto) throws RuleException {
        if (dto.getIndTipo() == FormaPagoEnum.DEFECTO.getValue() || dto.getIndTipo() == FormaPagoEnum.DOMICILIACION.getValue()) {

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

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getValue() && !validateIBAN(dto.getCodCCCCobro())) {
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
        iban = UtilsEnum.cleanSpacesAndDashes(iban);

        return ValidateCCCIBAN.instance.validarIBAN(iban);
    }
}