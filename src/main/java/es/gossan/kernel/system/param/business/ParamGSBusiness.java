package es.gossan.kernel.system.param.business;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.gs.param.TipoGSEnum;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.mapper.ParamGSMapper;

public class ParamGSBusiness extends AdapterBasicBusiness<ParamGSDTO, ParamGSMapper> implements IParamGSBusiness, Serializable {

    private static final long serialVersionUID = 184564712250334402L;

    private static final String KEY = "key";

    private static final String FILTER_PATTERN = ".+%s(\\d+).*";
    private static final String FILTER_KEY_CAT_CLIENTE = "_CAT_CLIENTE=";
    private static final String FILTER_KEY_FECHA_EMISION = "_FECHA_EMISION=";
    private static final String FILTER_KEY_TIP_DOCUM = "_TIP_DOCUM=";
    private static final String FILTER_KEY_SERIE = "_SERIE=";

    private CacheGSParamService cacheGSParamService;

    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ParamGSDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        try {
            if (getDao().exist(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_CREATE));
            }
        } catch (RuleException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }

        if (dto.getTipo() == null) {
            dto.setTipo(TipoGSEnum.SIMPLE);
        }
        if (StringUtils.isBlank(dto.getToken())) {
            dto.setToken(",");
        }
    }

    @Override
    protected void beforeModify(ParamGSDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PARAM_GS_BUSINESS, GenericErrorEnum.ERROR_0001);
        if (dto.getKey() == null)
            throw new ApiException(ClassIdEnum.CLASS_PARAM_GS_BUSINESS, GenericErrorEnum.ERROR_0002, KEY);
    }

    @Override
    protected void beforeFindById(ParamGSDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PARAM_GS_BUSINESS, GenericErrorEnum.ERROR_0001);
        if (dto.getKey() == null)
            throw new ApiException(ClassIdEnum.CLASS_PARAM_GS_BUSINESS, GenericErrorEnum.ERROR_0002, KEY);
    }

    @Override
    public ParamGSDTO findById(ParamGSDTO dto) throws BusinessException, RuleException {
        Optional<ParamGSDTO> param = cacheGSParamService.getParam(dto.getKey());

        if (param.isPresent())
            return param.get();

        return null;
    }

    @Override
    protected void afterModify(ParamGSDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        cacheGSParamService.setParam(dto);
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        } else {
            return obtenerParametro(parametro.getKey());
        }
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }
        return obtenerValor(parametro.name());
    }

    @Override
    public String obtenerValor(final String parametro) throws BusinessException {
        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }
        ParamGSDTO p = obtenerParametro(parametro);
        return p != null ? p.getValor() : null;
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro) throws BusinessException {

        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }

        try {
            ParamGSDTO dto = new ParamGSDTO();
            dto.setKey(parametro);
            return findById(dto);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }

    @Override
    public String obtenerValor(final String parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro, Filters filters) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        } else {
            if (filters == null)
                return obtenerParametro(parametro);

            return obtenerParametro(parametro.getKey(), filters);
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro, Filters filters) throws BusinessException {

        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }

        if (filters == null)
            return obtenerParametro(parametro);

        return findParamFilters(cacheGSParamService.getAll(), parametro, filters);
    }

    /**
     * <p>
     * Devuelve el parámetro que coinciza con los filtros aplicados
     * </p>
     * <p>
     * El ID del parámetro en GS_PARAM podrá estár formado por el nombre del parámetro seguido por: <br>
     * _SERIE + codSerie <br>
     * _TIPDOCUM + codTipDocum <br>
     * _CATCLIENTE + codCadCliente <br>
     * # + fecha en formado yyyymmdd <br>
     * <br>
     * Ejemplos: <br>
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2 <br>
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2_SERIE1 <br>
     * IMPRESION_LOGO_FACTURA#20200201 <br>
     * IMPRESION_LOGO_FACTURA_CATCLIENTE1#20200201 <br>
     * IMPRESION_LOGO_FACTURA#20200201_SERIE25
     * 
     * @return Parámetro localizado
     */
    private ParamGSDTO findParamFilters(List<ParamGSDTO> listParam, String paramId, Filters filters) {
        ParamGSDTO[] values = { null, null, null, null, null };
        int prioridad;
        boolean isValid;
        Pattern pattern = null;
        Matcher matcher = null;

        for (ParamGSDTO param : listParam) {

            if (param.getKey().startsWith(paramId)) {
                prioridad = 0;

                // Verifico que el parametro obtenido corresponde a la clave solicitada
                int indexSerie = param.getKey().indexOf(FILTER_KEY_SERIE);
                int indexTipDocum = param.getKey().indexOf(FILTER_KEY_TIP_DOCUM);
                int indexFechaEmision = param.getKey().indexOf(FILTER_KEY_FECHA_EMISION);
                int indexCatCliente = param.getKey().indexOf(FILTER_KEY_CAT_CLIENTE);

                int indexMenor = 9999;

                if (indexSerie > -1 && indexSerie < indexMenor)
                    indexMenor = indexSerie;

                if (indexTipDocum > -1 && indexTipDocum < indexMenor)
                    indexMenor = indexTipDocum;

                if (indexFechaEmision > -1 && indexFechaEmision < indexMenor)
                    indexMenor = indexFechaEmision;

                if (indexCatCliente > -1 && indexCatCliente < indexMenor)
                    indexMenor = indexCatCliente;

                if (indexMenor > -1 && indexMenor < 9999)
                    isValid = param.getKey().substring(0, indexMenor).equals(paramId);
                else
                    isValid = param.getKey().equals(paramId);

                // Comienzo las validaciones de cada parámetro
                if (isValid && indexSerie > -1) {
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_SERIE));
                    matcher = pattern.matcher(param.getKey());

                    if (filters.getCodNumSerie() != null //
                            && filters.getCodNumSerie() != 0 //
                            && matcher.matches()//
                            && matcher.group(1).equals(filters.getCodNumSerie().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexTipDocum > -1) {
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_TIP_DOCUM));
                    matcher = pattern.matcher(param.getKey());

                    if (filters.getIndTipoDocumento() != null //
                            && filters.getIndTipoDocumento() != 0 //
                            && matcher.matches() //
                            && matcher.group(1).equals(filters.getIndTipoDocumento().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexFechaEmision > -1) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_FECHA_EMISION));
                    matcher = pattern.matcher(param.getKey());

                    if (matcher.matches()) {
                        Date fechaParametro = null;

                        try {
                            fechaParametro = sdf.parse(matcher.group(1));
                        } catch (ParseException e) {
                            // No hacemos nada
                        }

                        if (filters.getFechaEmision() != null && fechaParametro != null && fechaParametro.compareTo(filters.getFechaEmision()) <= 0) {
                            prioridad++;
                        } else {
                            isValid = false;
                        }
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexCatCliente > -1) {
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_CAT_CLIENTE));
                    matcher = pattern.matcher(param.getKey());

                    if (filters.getCodCatCliente() != null //
                            && filters.getCodCatCliente() != 0 //
                            && matcher.matches() //
                            && matcher.group(1).equals(filters.getCodCatCliente().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid) {
                    values[prioridad] = param;
                }
            }
        }

        ParamGSDTO value = null;

        for (int i = values.length - 1; i >= 0; i--) {
            if (values[i] != null) {
                value = values[i];
                break;
            }
        }

        return value;
    }

    @Override
    protected void afterCreate(ParamGSDTO dto, ParamGSDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        cacheGSParamService.setParam(created);
    }

    @Override
    public void persistirValor(String parametro, String valor) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = obtenerParametro(parametro);

        if (param == null) {
            param = new ParamGSDTO(parametro);
            param.setValor(valor);
            create(param);
        } else {
            param.setValor(valor);
            modify(param);
        }
    }

    public void setCacheGSParamService(CacheGSParamService cacheGSParamService) {
        this.cacheGSParamService = cacheGSParamService;
    }
}