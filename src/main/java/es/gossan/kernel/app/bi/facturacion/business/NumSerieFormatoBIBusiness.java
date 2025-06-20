package es.gossan.kernel.app.bi.facturacion.business;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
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

    private INumFacturaBIBusiness numFacturaBIBusiness;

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

    @Override
    public String getNumSerieFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {

        try {
            NumSerieFormatoBIDTO numSerieFormato = getNumSerieFormato(factura);

            NumFacturaBIDTO numFactura = getNumFactura(factura, numSerieFormato);

            String numFacturaFortameado = formatearNumeroFactura(numSerieFormato.getName(), numFactura.getAnyo(), numFactura.getNumFactura());

            numFactura.setNumFactura(numFactura.getNumFactura() + 1);
            numFacturaBIBusiness.modify(numFactura);

            return numFacturaFortameado;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private NumSerieFormatoBIDTO getNumSerieFormato(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        NumSerieFormatoBIDTO numSerieFormato = new NumSerieFormatoBIDTO();
        numSerieFormato.setIndTipo(factura.getTipDocum());
        numSerieFormato.setCodNumFactura(factura.getNumSerieBIDTO().getId());

        List<NumSerieFormatoBIDTO> numSerieFormatoList = find(numSerieFormato);

        if (numSerieFormatoList == null || numSerieFormatoList.isEmpty()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se ha encontrado formato de numero de serie adsociado a ese tipo de factura");
        }

        if (numSerieFormatoList.size() > 1) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No debe haber más de un formato de numero de serie para un tipo de factura");
        }

        return numSerieFormatoList.get(0);
    }

    private NumFacturaBIDTO getNumFactura(FacturaBIDTO factura, NumSerieFormatoBIDTO numSerieFormato)
            throws BusinessException, RuleException, ApiException {

        String anyoFechaEmision = getAnyoFechaEmision(factura.getFecEmision());
        NumFacturaBIDTO numFactura = new NumFacturaBIDTO();
        numFactura.setTipProceso(numSerieFormato.getCodNumFactura().intValue());
        numFactura.setAnyo(numSerieFormato.getIndReinicio() == 1 ? anyoFechaEmision : "9999");

        List<NumFacturaBIDTO> numFacturaList = numFacturaBIBusiness.find(numFactura);

        if (numFacturaList != null && numFacturaList.size() > 1) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No debe haber más de un numero de factura para un tipo de formato de numero de serie");
        }

        if (numFacturaList == null || numFacturaList.isEmpty()) {
            numFactura = new NumFacturaBIDTO();
            numFactura.setTipProceso(numSerieFormato.getCodNumFactura().intValue());
            numFactura.setAnyo(numSerieFormato.getIndReinicio() == 1 ? anyoFechaEmision : "9999");
            numFactura.setNumFactura(1L);

            return numFacturaBIBusiness.create(numFactura);
        } else {
            return numFacturaList.get(0);
        }
    }

    private String getAnyoFechaEmision(Date fechaEmision) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaEmision);
        return String.valueOf(cal.get(Calendar.YEAR));
    }

    public String formatearNumeroFactura(String formato, String anyoFechaEmision, Long numFactura) throws BusinessException {

        if (formato.contains("%YYYY%")) {
            formato = formato.replace("%YYYY%", anyoFechaEmision);
        } else if (formato.contains("%YY%")) {
            formato = formato.replace("%YY%", anyoFechaEmision.substring(2, 4));
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El formato para el año del número de la factura  no se ha especificado corrctamente, debe ser de dos (%YY%) o cuatro (%YYYY%) dígitos");
        }

        if (formato.contains("%06d") || formato.contains("%06ld")) {
            formato = formato.replace("%06d", String.format("%06d", numFactura));
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El formato para el número de correlativo del número de la factura  no se ha especificado corrctamente, debe ser de seis dígitos completado por el número cero (0) a la derecha (%06d o %06ld) hasta completar la longitud total especificada");
        }

        return formato;
    }

    public void setNumFacturaBIBusiness(INumFacturaBIBusiness numFacturaBIBusiness) {
        this.numFacturaBIBusiness = numFacturaBIBusiness;
    }
}