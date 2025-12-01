package es.gossan.kernel.app.ge.query.business;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;

import es.gossan.common.dto.app.ge.query.ClaseQueryEnum;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.QueryInfoDTO;
import es.gossan.common.dto.app.re.informes.LogReportDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.re.informes.business.ILogReportingBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public class QueryExecute implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(QueryExecute.class);

    private Connection conn;
    private DataSource dataSource;
    private List<QueryGEDTO> list;
    private int contador = 0; // contador de query's
    private Map<String, ?> params = null;
    private IUtilsMessages utilsMessages;
    private boolean logInformesDDBB;
    private ILogReportingBusiness logReportingBusiness;
    private String username;
    private QueryExcuteListener listener;

    public QueryExecute(DataSource dataSource, List<QueryGEDTO> list, Map<String, ?> params, IUtilsMessages utilsMessages) {
        this(dataSource, list, params, utilsMessages, false, null, null);
    }

    public QueryExecute(DataSource dataSource, List<QueryGEDTO> list, Map<String, ?> params, IUtilsMessages utilsMessages, Boolean log,
            ILogReportingBusiness logReportingBusiness, String username) {
        this.list = list;
        this.dataSource = dataSource;
        this.contador = 1;
        this.params = params != null ? params : new HashMap<>();
        this.utilsMessages = utilsMessages;
        this.logInformesDDBB = log;
        this.logReportingBusiness = logReportingBusiness;
        this.username = username;

        listener = null;
    }

    private boolean runQueryParamXML(QueryExcuteListener queryExceteListener, QueryGEDTO query) throws BusinessException {
        List<Map<String, Object>> values = null;
        Map<String, Object> map = null;
        QueryInfoDTO queryInfo = null;
        boolean error = false;
        int rowCount = 0;
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = null;
        MapSqlParameterSource mapSqlParamSource = null;
        SqlRowSet sqlRs = null;

        if (!StringUtils.isBlank(query.getTxtQuery())) {
            queryInfo = new QueryInfoDTO();
            queryInfo.setDatos(null);

            if (query.getCodClase() != null && query.getCodClase().intValue() == ClaseQueryEnum.SELECT.getValue()) {
                if (!StringUtils.isBlank(query.getTxtField())) {
                    values = new ArrayList<>();

                    LogReportDTO log = new LogReportDTO();

                    namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(this.dataSource);

                    mapSqlParamSource = this.setQueryParamsXML();

                    try {
                        logger.info("##### Informe>>  {} - {}", query.getName(), query.getId());

                        log.setError(0);
                        log.setTxtNombre(query.getName());
                        log.setTxtUser(username == null ? "" : username);
                        log.setTipo(Constantes.TipoLogReportingEnum.QUERY);
                        log.setNumIni(String.valueOf(System.currentTimeMillis()));

                        sqlRs = namedParameterJdbcTemplate.queryForRowSet(query.getTxtQuery(), mapSqlParamSource);

                        log.setNumFin(String.valueOf(System.currentTimeMillis()));

                        while (sqlRs.next()) {
                            map = new HashMap<>();
                            for (String columnName : query.getTxtField().split(",")) {
                                map.put(columnName.trim(), sqlRs.getString(columnName.trim()));
                            }
                            values.add(map); // fila
                        }

                        queryInfo.setDatos(values);

                    } catch (DataAccessException e) {
                        queryInfo.setError(1);
                        queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));

                        error = true;

                        logger.error((query != null && query.getId() != null) ? "id Query: " + query.getId() : "");
                        logger.error(e.getMessage(), e);

                        log.setError(1);
                    } finally {
                        logger.info("##### Informe>>  {} # error: {} # ini: {} # fin: {}", log.getTxtNombre(), log.getError(), log.getNumIni(),
                                log.getNumFin());

                        if (logInformesDDBB) {
                            logReportingBusiness.addTrace(log);
                        }
                    }
                }
            } else {
                try {
                    namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(this.dataSource);

                    mapSqlParamSource = this.setQueryParamsXML();

                    rowCount = namedParameterJdbcTemplate.update(query.getTxtQuery(), mapSqlParamSource);

                    if (query.getCodClase().intValue() == ClaseQueryEnum.INSERT.getValue()) {
                        queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_INSERT, String.valueOf(rowCount)));
                    } else {
                        if (query.getCodClase().intValue() == ClaseQueryEnum.UPDATE.getValue()) {
                            queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_UPDATE, String.valueOf(rowCount)));
                        } else {
                            if (query.getCodClase().intValue() == ClaseQueryEnum.DELETE.getValue()) {
                                queryInfo.setMsg(
                                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_DELETE, String.valueOf(rowCount)));
                            }
                        }
                    }
                } catch (DataAccessException e) {
                    queryInfo.setError(1);
                    queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));

                    error = true;

                    logger.error((query != null && query.getId() != null) ? "id Query: " + query.getId() : "");
                    logger.error(e.getMessage(), e);
                }
            }

            if (queryExceteListener != null) {
                queryExceteListener.processResult(query, queryInfo, contador);
                contador++;
            }
        }

        return error;
    }

    private boolean runQueryParamTXT(QueryExcuteListener queryEscuteListener, QueryGEDTO query) throws SQLException, BusinessException {
        List<Map<String, Object>> values = null;
        Map<String, Object> map = null;
        QueryInfoDTO queryInfo = null;
        boolean error = false;
        int rowCount = 0;
        ResultSet rs = null;
        PreparedStatement ps = null;

        if (!StringUtils.isBlank(query.getTxtQuery())) {
            queryInfo = new QueryInfoDTO();
            queryInfo.setDatos(null);

            if (query.getCodClase() != null && query.getCodClase().intValue() == ClaseQueryEnum.SELECT.getValue()) {
                if (!StringUtils.isBlank(query.getTxtField())) {
                    values = new ArrayList<>();

                    LogReportDTO log = new LogReportDTO();

                    ps = conn.prepareStatement(query.getTxtQuery());

                    setQueryParamsTXT(query, ps);

                    try {
                        logger.info("##### Informe>>  {} - {}", query.getName(), query.getId());

                        log.setError(0);
                        log.setTxtNombre(query.getName());
                        log.setTxtUser(username == null ? "" : username);
                        log.setTipo(Constantes.TipoLogReportingEnum.QUERY);
                        log.setNumIni(String.valueOf(System.currentTimeMillis()));

                        rs = ps.executeQuery();

                        log.setNumFin(String.valueOf(System.currentTimeMillis()));

                        while (rs.next()) {
                            map = new HashMap<>();
                            for (String columnName : query.getTxtField().split(",")) {
                                map.put(columnName.trim(), rs.getString(columnName.trim()));
                            }
                            values.add(map); // fila
                        }

                        queryInfo.setDatos(values);

                    } catch (SQLException e) {
                        queryInfo.setError(1);
                        queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));

                        error = true;

                        logger.error((query != null && query.getId() != null) ? "id Query: " + query.getId() : "");
                        logger.error(e.getMessage(), e);

                        log.setError(1);
                    } finally {
                        if (rs != null) {
                            try {
                                rs.close();
                            } catch (Exception ex) {
                                logger.error(ex.getMessage(), ex);
                            }
                        }

                        if (ps != null) {
                            try {
                                ps.close();
                            } catch (Exception ex) {
                                logger.error(ex.getMessage(), ex);
                            }
                        }

                        logger.info("##### Informe>>  {} # error: {} # ini: {} # fin: {}", log.getTxtNombre(), log.getError(), log.getNumIni(),
                                log.getNumFin());

                        if (logInformesDDBB) {
                            logReportingBusiness.addTrace(log);
                        }
                    }
                }
            } else {
                try {
                    ps = conn.prepareStatement(query.getTxtQuery());

                    setQueryParamsTXT(query, ps);

                    rowCount = ps.executeUpdate();

                    if (query.getCodClase().intValue() == ClaseQueryEnum.INSERT.getValue()) {
                        queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_INSERT, String.valueOf(rowCount)));
                    } else {
                        if (query.getCodClase().intValue() == ClaseQueryEnum.UPDATE.getValue()) {
                            queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_UPDATE, String.valueOf(rowCount)));
                        } else {
                            if (query.getCodClase().intValue() == ClaseQueryEnum.DELETE.getValue()) {
                                queryInfo.setMsg(
                                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_DELETE, String.valueOf(rowCount)));
                            }
                        }
                    }
                } catch (SQLException e) {
                    queryInfo.setError(1);
                    queryInfo.setMsg(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));

                    error = true;

                    logger.error((query != null && query.getId() != null) ? "id Query: " + query.getId() : "");
                    logger.error(e.getMessage(), e);
                } finally {
                    if (ps != null) {
                        try {
                            ps.close();
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }

            if (queryEscuteListener != null) {
                queryEscuteListener.processResult(query, queryInfo, contador);
                contador++;
            }
        }

        return error;
    }

    public void run() {
        try {
            boolean error = false;

            if (dataSource != null && list != null && !list.isEmpty()) {

                conn = dataSource.getConnection();

                for (QueryGEDTO item : list) {
                    if (item.isParamFormatXML()) {
                        error = error || runQueryParamXML(listener, item);
                    } else {
                        error = error || runQueryParamTXT(listener, item);
                    }
                }

                if (!conn.getAutoCommit()) {
                    if (!error) {
                        conn.commit();
                    } else {
                        conn.rollback();
                    }
                    conn.setAutoCommit(true);
                }
            }

            if (listener != null) {
                listener.stopAction();
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    private MapSqlParameterSource setQueryParamsXML() {
        MapSqlParameterSource paramSource = new MapSqlParameterSource();

        if (this.params != null && !this.params.isEmpty()) {
            for (Entry<String, ?> paramLoop : this.params.entrySet()) {
                paramSource.addValue(paramLoop.getKey(), paramLoop.getValue());
            }
        }

        return paramSource;
    }

    private void setQueryParamsTXT(QueryGEDTO item, PreparedStatement pstmt) throws SQLException {
        if (!StringUtils.isBlank(item.getTxtParam())) {
            int paramPos = 1;
            Object value = null;
            for (String key : StringUtils.split(item.getTxtParam(), ",")) {
                value = params.get(key.trim());

                if (value == null) { // se deconoce el tipo por tanto se asume q si es nulo lo tratamos como cadena
                    pstmt.setNull(paramPos, java.sql.Types.VARCHAR);
                } else {
                    if (value instanceof Integer integerValue) {
                        pstmt.setInt(paramPos, integerValue);
                    } else {
                        if (value instanceof Long longValue) {
                            pstmt.setLong(paramPos, longValue);
                        } else {
                            if (value instanceof Double doubleValue) {
                                pstmt.setDouble(paramPos, doubleValue);
                            } else {
                                if (value instanceof Float floatValue) {
                                    pstmt.setFloat(paramPos, floatValue);
                                } else {
                                    if (value instanceof BigDecimal bigDecimalValue) {
                                        pstmt.setBigDecimal(paramPos, bigDecimalValue);
                                    } else {
                                        if (value instanceof String stringValue) {
                                            pstmt.setString(paramPos, stringValue);
                                        } else {
                                            if (value instanceof Date dateValue) {
                                                pstmt.setDate(paramPos, new java.sql.Date((dateValue).getTime()));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                paramPos++;
            }
        }
    }

    public void addListener(QueryExcuteListener listener) {
        this.listener = listener;
    }
}
