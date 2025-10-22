package es.gossan.kernel.app.bi.facturacion.business;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
import es.gossan.common.dto.model.bi.facturacion.NumSerieFormatoBIDTO;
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

    public static final String YY_FORMAT = "%YY%";
    public static final String YYYY_FORMAT = "%YYYY%";
    public static final String YYMM_FORMAT = "%YYMM%";
    /**
     * N es el número de dígitos.
     */
    public static final String LD_FORMAT = "%0Nld";

    private INumFacturaBIBusiness numFacturaBIBusiness;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(NumSerieFormatoBIDTO dto) throws RuleException, BusinessException {
        try {
            int stringLength;

            if (StringUtils.isBlank(dto.getName()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_SERIE_FORMATO_FIELD_NAME);

            if (!isFormatoValido(dto.getName()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_INVALID);

            if ((stringLength = stringLengthUTF8(dto.getName())) > NumSerieFormatoBIDTO.NAME_SIZE)
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_SERIE_FORMATO_FIELD_NAME, String.valueOf(stringLength),
                        String.valueOf(NumSerieFormatoBIDTO.NAME_SIZE));

            if (dto.getTipo() == null)
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_SERIE_FORMATO_FIELD_TIPO);

            if (dto.getCodNumFactura() == null)
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_SERIE_FORMATO_FIELD_NUMERACION);

            if (dto.getIndReinicio() == null)
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_NUM_SERIE_FORMATO_FIELD_IND_REINICIO);

            if (getDao().exists(dto) > 0)
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE);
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

        // Validación año y mes 2 dígitos
        pattern = Pattern.compile("%Y{2}M{2}%");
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
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO);
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public String getNumSerieFactura(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        NumSerieFormatoBIDTO numSerieFormato = getNumSerieFormato(factura);

        Calendar cal = Calendar.getInstance();
        cal.setTime(factura.getFecEmision());
        int anyoFechaEmision = cal.get(Calendar.YEAR);
        int monthFechaEmision = cal.get(Calendar.MONTH) + 1;

        NumFacturaBIDTO numFactura = getNumFactura(anyoFechaEmision, monthFechaEmision, numSerieFormato);

        String numFacturaFortameado = formatearNumeroFactura(numSerieFormato.getName(), anyoFechaEmision, monthFechaEmision,
                numFactura.getNumFactura());

        numFactura.setNumFactura(numFactura.getNumFactura() + 1);

        numFacturaBIBusiness.modify(numFactura);

        return numFacturaFortameado;
    }

    private NumSerieFormatoBIDTO getNumSerieFormato(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        NumSerieFormatoBIDTO numSerieFormato = new NumSerieFormatoBIDTO();
        numSerieFormato.setIndTipo(factura.getTipDocum());
        numSerieFormato.setNumSerie(factura.getNumSerieBIDTO());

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

    /**
     * <p>
     * Recupera el registro de numeración de factura asociado a un tipo de proceso, el año y el mes, dependiendo de la política de reinicio definida.
     * </p>
     *
     * <p>
     * Si no se encuentra un registro existente, crea uno nuevo con el número de factura inicial '1'.
     * </p>
     *
     * <p>
     * La lógica de búsqueda se ajusta según el indicador de reinicio (`indReinicio`):
     * <ul>
     * <li>{@code ANUAL}: La búsqueda incluye el año y el mes '99'.</li>
     * <li>{@code MENSUAL}: La búsqueda incluye el año y el mes (formateado con dos dígitos).</li>
     * <li>{@code NO}: La búsqueda utiliza el año '9999' y el mes '99' (numeración continua global).</li>
     * </ul>
     * </p>
     * 
     * @param anyoFechaEmision
     *            El año de la fecha de emisión (ej: 2025). Utilizado para reinicios ANUAL o MENSUAL.
     * @param mesFechaEmision
     *            El mes de la fecha de emisión (ej: 1 a 12). Utilizado solo para reinicios MENSUAL.
     * @param numSerieFormato
     *            El DTO que contiene el tipo de proceso (`CodNumFactura`) y la política de reinicio (`IndReinicio`).
     * @return El objeto {@link NumFacturaBIDTO} encontrado o recién creado, que contiene el último número de factura asignado para el contexto
     *         definido.
     */
    private NumFacturaBIDTO getNumFactura(int anyoFechaEmision, int mesFechaEmision, NumSerieFormatoBIDTO numSerieFormato)
            throws BusinessException, RuleException, ApiException {

        NumFacturaBIDTO numFactura = new NumFacturaBIDTO();
        numFactura.setId(numSerieFormato.getCodNumFactura());

        switch (numSerieFormato.getIndReinicio()) {
            case ANUAL:
                numFactura.setAnyo(String.valueOf(anyoFechaEmision));
                numFactura.setMes("99");
                break;
            case MENSUAL:
                numFactura.setAnyo(String.valueOf(anyoFechaEmision));
                numFactura.setMes(StringUtils.leftPad(String.valueOf(mesFechaEmision), 2, '0'));
                break;
            case NO:
                numFactura.setAnyo("9999");
                numFactura.setMes("99");
                break;
        }

        NumFacturaBIDTO numFacturaBD = numFacturaBIBusiness.findByIdForUpdate(numFactura);

        if (numFacturaBD == null) {
            numFactura.setNumFactura(1L);

            return numFacturaBIBusiness.create(numFactura);
        } else {
            return numFacturaBD;
        }
    }

    public static String formatearNumeroFactura(String formato, int anyoFechaEmision, int mesFechaEmision, Long numFactura) {
        if (formato.contains(YYYY_FORMAT))
            formato = formato.replace(YYYY_FORMAT, String.valueOf(anyoFechaEmision));
        else if (formato.contains(YY_FORMAT))
            formato = formato.replace(YY_FORMAT, StringUtils.right(String.valueOf(anyoFechaEmision), 2));
        else if (formato.contains(YYMM_FORMAT))
            formato = formato.replace(YYMM_FORMAT,
                    StringUtils.right(String.valueOf(anyoFechaEmision), 2) + StringUtils.leftPad(String.valueOf(mesFechaEmision), 2, '0'));

        // En Java no se admite %0Nld donde N es el número de dígitos.
        // Corrijo el formato si es necesario.
        formato = formato.replaceAll(LD_FORMAT.replace("N", "(\\d+)"), LD_FORMAT.replace("Nl", "$1"));

        return String.format(formato, numFactura);
    }

    public void setNumFacturaBIBusiness(INumFacturaBIBusiness numFacturaBIBusiness) {
        this.numFacturaBIBusiness = numFacturaBIBusiness;
    }
}