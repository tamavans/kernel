package es.gossan.kernel.app.ge.query.business;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.query.ClaseQueryEnum;
import es.gossan.common.dto.app.ge.query.ParserQueryEnum;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.QueryInfoDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.app.ge.query.TipoQueryEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.system.ColumnModel;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.ge.query.mapper.QueryGEMapper;
import es.gossan.kernel.app.re.informes.business.ILogReportingBusiness;
import es.gossan.kernel.app.re.informes.business.IReportingBusiness;
import es.gossan.kernel.app.re.informes.business.ReportingBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.exceptions.http.NotFoundRequestException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueryGEBusiness extends AdapterBasicBusiness<QueryGEDTO, QueryGEMapper> implements IQueryGEBusiness {

    private static final long serialVersionUID = 4903082348830910277L;

    private static final int MAX_LENGTH_NAME = 200;
    private static final int MAX_LENGTH_TXT_QUERY = 4000;
    private static final int MAX_LENGTH_TXT_FIELD = 4000;
    private static final int MAX_LENGTH_TXT_PARAM = 4000;
    private static final int MAX_LENGTH_DESCRIPCION = 500;
    private static final int MAX_LENGTH_TXT_PERMISO = 50;

    private GosSecurity gosSecurity;
    private ILogReportingBusiness logReportingBusiness;
    private IContextApp contextApp;
    private IParamGSBusiness paramGSBusiness;
    private IReportingBusiness reportingBusiness;
    private DataSource dataSource;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(QueryGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(QueryGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(QueryGEDTO dto) throws RuleException, BusinessException {
        int stringLength;

        // Obligatorios
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_NAME)));
        }

        if (StringUtils.isBlank(dto.getTxtQuery())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_QUERY)));
        }

        if (StringUtils.isBlank(dto.getTxtField())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_FIELD)));
        }

        if (dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TIPO)));
        }

        // Tamaño
        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > MAX_LENGTH_NAME) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_NAME), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_NAME)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtQuery())) > MAX_LENGTH_TXT_QUERY) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_QUERY), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_QUERY)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtField())) > MAX_LENGTH_TXT_FIELD) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_FIELD), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_FIELD)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtParam())) > MAX_LENGTH_TXT_PARAM) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_PARAM), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_PARAM)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getDescription())) > MAX_LENGTH_DESCRIPCION) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_DESCRIPCION), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_DESCRIPCION)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtPermiso())) > MAX_LENGTH_TXT_PERMISO) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_PERMISO), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_PERMISO)));
        }

        // Sólo permitimos SELECT
        ClaseQueryEnum clase = ParserQueryEnum.instance.getClaseQuery(dto.getTxtQuery());
        if (clase != null) {
            dto.setCodClase(clase.getValue());
        }

        if (dto.getCodClase() == null || !Objects.equals(dto.getCodClase(), ClaseQueryEnum.SELECT.getValue())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_SELECT));
        }

        // Tiene que tener la clausula FROM
        if (!ParserQueryEnum.instance.tieneFrom(dto.getTxtQuery())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_FROM));
        }

        // No se permite * en la clausula SELECT
        if (ParserQueryEnum.instance.tieneSelectAsterico(dto.getTxtQuery())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_SELECT_PLUS));
        }

        // Seteamos valores por defecto
        if (dto.getTipo().getId().longValue() == TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValue()) {
            if (dto.getCodOrden() == null) {
                try {
                    dto.setCodOrden(getDao().obtenerOrdenMaximo(dto));
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }

            if (dto.getCodProceso() == null) {
                dto.setCodProceso(1l);
            }
        } else {
            dto.setCodProceso(null);
        }

        dto.setTxtPermiso(StringUtils.upperCase(dto.getTxtPermiso()));
    }

    @Override
    protected void securityFindId(QueryGEDTO dto) throws RuleException, BusinessException {
        super.securityFindId(dto);
        if (!gosSecurity.tienePermiso(GosPermisosEnum.PROCEDIMIENTO_VERIFICACION)
                && (dto == null || dto.getTipo() == null || dto.getTipo().getId() == null || (dto.getTipo() != null && dto.getTipo().getId() != null
                        && dto.getTipo().getId().longValue() == TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValue()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    public List<String> permisosQuerys() throws BusinessException {
        try {
            return getDao().permisosQuerys();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterFind(List<QueryGEDTO> list, QueryGEDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);
        if (list != null && !list.isEmpty()) {
            List<QueryGEDTO> toDel = list.stream()
                    .filter(item -> !StringUtils.isBlank(item.getTxtPermiso()) && !gosSecurity.tienePermiso(item.getTxtPermiso()))
                    .collect(Collectors.toList());
            if (toDel != null && toDel.isEmpty()) {
                toDel.stream().forEach(item -> list.remove(item));
            }
        }
    }

    @Override
    public ResultadosQuery executeQuery(Long id) throws BusinessException, RuleException, ApiException {
        List<FieldItemDTO> filtros = new ArrayList<>();

        return executeQuery(filtros, id);
    }

    @Override
    public ResultadosQuery executeQuery(Long id, Long periodo) throws BusinessException, RuleException, ApiException {
        List<FieldItemDTO> filtros = new ArrayList<>();

        filtros.add(new FieldItemDTO(FieldTypeParser.ENTERO, Constantes.App.PARAMETRO_COD_PERIODO, periodo.toString()));

        return executeQuery(filtros, id);
    }

    @Override
    public ResultadosQuery executeQuery(List<FieldItemDTO> filtros, Long id) throws BusinessException, RuleException, ApiException {
        ResultadosQuery rsQuery = new ResultadosQuery();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOG_INFORMES);
        boolean logInformesDDBB = param != null && !StringUtils.isBlank(param.getValor());

        QueryGEDTO query = findById(new QueryGEDTO(id));
        if (query != null) {

            // Si el parametro DOMINIO está en la query, añado el filtro por dominio
            List<FieldItemDTO> queryParamList = this.params(query);

            for (FieldItemDTO paramLoop : queryParamList) {
                if (StringUtils.equalsIgnoreCase(ReportingBusiness.PARAMETRO_DOMINIO, paramLoop.getName())) {
                    GosUserDTO gu = contextApp.getUser();
                    StringBuilder sbuild = new StringBuilder();

                    if (gu != null && gu.getDominios() != null && !gu.getDominios().isEmpty()) {

                        for (DomainDTO d : gu.getDominios()) {
                            sbuild.append(d.getId()).append(",");
                        }
                    } else {
                        sbuild.append("-1,");
                    }

                    filtros.add(new FieldItemDTO(FieldTypeParser.TEXTO, Constantes.App.PARAMETRO_DOMINIO, sbuild.substring(0, sbuild.length() - 1)));

                    break;
                }
            }

            HashMap<String, Object> map = new HashMap<>();
            for (FieldItemDTO f : filtros) {
                map.put(f.getName(), f.getValue());
            }

            QueryExecute qth = new QueryExecute(dataSource, Arrays.asList(query), map, utilsMessages, logInformesDDBB, logReportingBusiness,
                    contextApp.getUser().getUsername());
            qth.run((info, dto, estado) -> {
                QueryGEBusiness.this.proceso(rsQuery, info, dto);
            });
        }

        return rsQuery;
    }

    private void proceso(ResultadosQuery rsQuery, QueryGEDTO info, QueryInfoDTO datos) {

        if (datos != null) {
            rsQuery.setDescription(StringUtils.trim(info.getDescription()));
            if (datos.getError() == 0) {
                if (datos.getDatos() != null) {
                    List<ColumnModel> columns = new ArrayList<>();

                    for (String key : info.getTxtField().split(",")) {
                        columns.add(new ColumnModel(key.trim(), key.trim()));
                    }

                    rsQuery.setValue(datos.getDatos());
                    rsQuery.setColumn(columns);
                    rsQuery.setTexto(null);
                } else {
                    rsQuery.setTexto(datos.getMsg());
                }
            } else {
                rsQuery.setTexto(datos.getMsg());
            }
        }
    }

    /**
     * Nos podemos encontrar dos formas de indicar los parámetros de la consulta:
     * 
     * <br>
     * 1.- Mediante una XML, lo tratamos como si fuese un informe de Jasper
     * 
     * <br>
     * 2.- Texto separado por coma
     * 
     * @throws ApiException
     */
    public List<FieldItemDTO> params(QueryGEDTO query) throws BusinessException, ApiException {
        ReportingDTO reporting;
        StringBuilder informe;
        FieldItemDTO fieldItem;
        List<FieldItemDTO> parametros = new ArrayList<>();

        if (!StringUtils.isBlank(query.getTxtParam())) {
            if (query.isParamFormatXML()) {
                // Creo la estructura de un informe jasper
                informe = new StringBuilder();
                informe.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?><jasperReport>").append(query.getTxtParam()).append("</jasperReport>");

                reporting = new ReportingDTO();
                reporting.setIstream(new ByteArrayInputStream(informe.toString().getBytes(StandardCharsets.UTF_8)));

                parametros = reportingBusiness.obtenerParametros(reporting).getFieldItem();
            } else {
                for (String key : StringUtils.split(query.getTxtParam(), ",")) {
                    fieldItem = new FieldItemDTO(FieldTypeParser.TEXTO, key.trim(), null);
                    fieldItem.setLabel(key.trim());
                    fieldItem.setRequired(false);
                    parametros.add(fieldItem);
                }
            }
        }

        return parametros;
    }

    @Override
    public List<FieldItemDTO> params(Long id) throws BusinessException, RuleException, ApiException {
        QueryGEDTO query;

        query = findById(new QueryGEDTO(id));

        if (query != null) {
            return this.params(query);
        } else {
            throw new NotFoundRequestException();
        }
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setLogReportingBusiness(ILogReportingBusiness logReportingBusiness) {
        this.logReportingBusiness = logReportingBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }
}