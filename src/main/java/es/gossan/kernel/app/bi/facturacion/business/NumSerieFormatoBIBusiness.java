package es.gossan.kernel.app.bi.facturacion.business;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.NumSerieFormatoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieFormatoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NumSerieFormatoBIBusiness extends AdapterBasicBusiness<NumSerieFormatoBIDTO, NumSerieFormatoBIMapper>
        implements INumSerieFormatoBIBusiness {

    private static final long serialVersionUID = 8501843165070621216L;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(NumSerieFormatoBIDTO dto) throws RuleException, BusinessException {
        try {
            int stringLength;

            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_FIELD_NOMBRE)));
            }

            if (!isFormatoValido(dto.getName())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_INVALID,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_FIELD_NOMBRE)));
            }

            if ((stringLength = stringLengthUTF8(dto.getName())) > 200) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_FIELD_NOMBRE), String.valueOf(stringLength),
                        String.valueOf(200)));
            }

            if (dto.getIndTipo() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
            }

            if (dto.getTipo() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_FIELD_TIPO)));
            }

            if (dto.getCodNumFactura() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_FIELD_NUMERACION)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private int stringLengthUTF8(String value) {
        return (value != null) ? value.getBytes(StandardCharsets.UTF_8).length : 0;
    }

    public static boolean isFormatoValido(String formato) {
        // Validación número de factura
        int countMatchNumber = 0;
        Pattern pattern = Pattern.compile("%([a-zA-Z0-9\\s][1-9]\\d*)?l?d");
        Matcher matcher = pattern.matcher(formato);

        while (matcher.find()) {
            countMatchNumber++;
        }

        // Validación año 4 dígitos
        int countMatchAnio = 0;
        pattern = Pattern.compile("%Y{4}%");
        matcher = pattern.matcher(formato);

        while (matcher.find()) {
            countMatchAnio++;
        }

        // Validación año 2 dígitos
        pattern = Pattern.compile("%Y{2}%");
        matcher = pattern.matcher(formato);

        while (matcher.find()) {
            countMatchAnio++;
        }

        return countMatchNumber == 1 && countMatchAnio < 2;
    }

    @Override
    protected void beforeCreate(NumSerieFormatoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(NumSerieFormatoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(NumSerieFormatoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}