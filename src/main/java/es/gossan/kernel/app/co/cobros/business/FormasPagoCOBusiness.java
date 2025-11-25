package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;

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
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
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

        initialice(dto);

        validate(dto);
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

        initialice(dto);

        validate(dto);
    }

    private void validate(FormaPagoCODTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_NAME);

        if (dto.getCodN19() == null)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_CODN19);

        if (dto.getIndTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_TIPO);

        if (dto.getIndVisible() < 0 || dto.getIndVisible() > 1)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_VISIBLE);

        if (dto.getIndPagoCobrado() < 0 || dto.getIndPagoCobrado() > 1)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_PAGO_COBRADO);

        switch (dto.getIndTipo()) {
            case TRANSFERENCIA:
                if (StringUtils.isBlank(dto.getCodCCCCobro()))
                    throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_CCC_COBRO);

                if (!IbanUtil.isValid(dto.getCodCCCCobro()))
                    throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_CCC_COBRO);
                break;

            case DEFECTO:
                if (dto.getCodN19().getValue() != 0)
                    validateDomiciliacion(dto);
                break;

            case DOMICILIACION:
                validateDomiciliacion(dto);
                break;

            default:
                // Nada que hacer
                break;
        }
    }

    private boolean validateIndFiscal(String indFiscal) {
        return (ValidateCIFNIF.instance.validateNIF(indFiscal) || //
                ValidateCIFNIF.instance.validateCIF(indFiscal) || //
                ValidateCIFNIF.instance.validateNIE(indFiscal));
    }

    private void initialice(FormaPagoCODTO dto) {
        if (dto.getIndTipo() == null)
            dto.setIndTipo(FormaPagoEnum.DEFECTO);

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION && dto.getIndTipo() != FormaPagoEnum.DEFECTO)
            dto.setCodN19(FormaPagoCOCodN19Enum.NO_ES_N19);

        if (dto.getIndPagoCobrado() == null)
            dto.setIndPagoCobrado(0);

        if (dto.getIndVisible() == null)
            dto.setIndVisible(1);

        if (dto.getIndPersona() == null)
            dto.setIndPersona(0); // Empresa

        if (dto.getIndFinanciacion() == null)
            dto.setIndFinanciacion(0);

        if (dto.getIndFiscal() != null)
            dto.setIndFiscal(UtilsEnum.cleanSpacesAndDashes(dto.getIndFiscal()));

        if (dto.getIndFiscalAlter() != null)
            dto.setIndFiscalAlter(UtilsEnum.cleanSpacesAndDashes(dto.getIndFiscalAlter()));

        if (dto.getCodCCCCobro() != null) {
            dto.setCodCCCCobro(UtilsEnum.cleanSpacesAndDashes(dto.getCodCCCCobro()));
            dto.setCodCCCCobro(dto.getCodCCCCobro().toUpperCase());
        }
    }

    private void validateDomiciliacion(FormaPagoCODTO dto) throws RuleException {
        if (dto.getCodN19().getValue() == 0)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_CODN19);

        if (StringUtils.isBlank(dto.getCodCCCCobro()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_CCC_COBRO);

        if (!IbanUtil.isValid(dto.getCodCCCCobro()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_CCC_COBRO);

        if (StringUtils.isBlank(dto.getIndFiscal()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_FISCAL);

        if (!validateIndFiscal(dto.getIndFiscal()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_FISCAL);

        if (StringUtils.isBlank(dto.getIndSufijoEnvio()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_SUFIJO_ENVIO);

        if (StringUtils.isBlank(dto.getTxtPresentador()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_TXT_PRESENTADOR);

        if (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_TXT_DESCRIPCION_DEFECTO);

        if (dto.getCodOficinaN19() == null)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_OFICINA_N19);

        if (dto.getCodBancoN19() == null)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_COD_BANCO_N19);

        if (StringUtils.isBlank(dto.getBic()))
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_BIC);

        if (dto.getIndFinanciacion() < 0 || dto.getIndFinanciacion() > 1)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_FINANCIACION);

        if (dto.getIndPersona() < 0 || dto.getIndPersona() > 1)
            throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_PERSONA);

        if (!StringUtils.isBlank(dto.getIndFiscalAlter())) {
            if (StringUtils.isBlank(dto.getTxtPresentadorAlter()))
                throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_TXT_PRESENTADOR_ALTER);

            if (!validateIndFiscal(dto.getIndFiscalAlter()))
                throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_FISCAL_ALTER);

            if (StringUtils.isBlank(dto.getIndSufijoAlter()))
                throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_SUFIJO_ALTER);

            if (dto.getIndPersonaAlter() == null)
                throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_PERSONA_ALTER);

            if (dto.getIndPersonaAlter() < 0 || dto.getIndPersonaAlter() > 1)
                throw new RuleException(ClassIdEnum.CLASS_FORMAS_PAGO_CO_BUSINESS, GenericErrorEnum.ERROR_0012,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMASPAGO_FIELD_IND_PERSONA_ALTER);
        }
    }
}