package es.gossan.kernel.system.business;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.QueryInfoDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.system.ColumnModel;
import es.gossan.common.dto.system.DiskDTO;
import es.gossan.common.dto.system.DiskStatusEnum;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.formatters.PeriodosFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.ge.query.business.IQueryGEBusiness;
import es.gossan.kernel.app.ge.query.business.QueryExecute;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.ssh.ISSHBusiness;

public class SystemInfoBusiness implements ISystemInfoBusiness {

    private static final Logger logger = LoggerFactory.getLogger(SystemInfoBusiness.class);

    private static final String KEY_USER_NAME = "USER_NAME";
    private static final String KEY_COD_PERIODO = "COD_PERIODO";
    private static final String VIEW_TABLESPACES = "SELECT Total.name \"Tablespace_Name\", nvl(Free_space, 0) Free_space, nvl(total_space-Free_space, 0) Used_space,  total_space FROM (select tablespace_name, sum(bytes/1024/1024) Free_Space from sys.dba_free_space group by tablespace_name ) Free, (select b.name, sum(bytes/1024/1024) TOTAL_SPACE from sys.v_$datafile a, sys.v_$tablespace B where a.ts# = b.ts# group by b.name ) Total WHERE Free.Tablespace_name(+) = Total.name ORDER BY Total.name";

    private IPeriodosBIBusiness periodosBIBusiness;
    private IQueryGEBusiness queryGEBusiness;
    private ISSHBusiness sshBusiness;
    private IContextApp contextApp;
    private IUtilsMessages utilsMessages;
    private DataSource dataSource;

    @Override
    public List<DiskDTO> loadDiskData() throws BusinessException {
        List<DiskDTO> discos = new ArrayList<>();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            if (sshBusiness.createConexionSSH("df -Ph", baos) == 0) {

                try (BufferedReader breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())))) {

                    String salida = "";
                    boolean lineaUno = false;
                    String[] contenido = null;
                    DiskDTO item = null;
                    Double porcentaje = null;
                    DecimalFormat dfmt = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);

                    while ((salida = breader.readLine()) != null) {

                        logger.info(salida);

                        if (lineaUno) {
                            // 0 1 2 3 4 5
                            // /dev/xvde1 20G 8.4G 11G 45% /
                            contenido = StringUtils.split(salida, " ");
                            if (contenido != null && contenido.length > 5) {
                                item = new DiskDTO(contenido[5], contenido[1], contenido[2], contenido[3]);
                                try {
                                    porcentaje = Double.parseDouble(contenido[4].substring(0, contenido[4].length() - 1));
                                    setEstatus(item, porcentaje);
                                    item.setPorcentaje(dfmt.format(porcentaje));
                                } catch (Exception e) {
                                    logger.error(e.getMessage(), e);
                                    item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.getValue());
                                }
                                discos.add(item);
                            }

                        } else {
                            lineaUno = true;
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return discos;
    }

    private void setEstatus(DiskDTO item, Double porcentaje) {
        if (porcentaje < 70) {
            item.setSatus(DiskStatusEnum.SIN_RIESGO.getValue());
        } else {
            if (porcentaje < 80) {
                item.setSatus(DiskStatusEnum.RIESGO.getValue());
            } else {
                if (porcentaje < 90) {
                    item.setSatus(DiskStatusEnum.RIESGO_IMPORTANTE.getValue());
                } else {
                    item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.getValue());
                }
            }
        }
    }

    @Override
    public List<DiskDTO> loadTableSpaceData() throws BusinessException {
        List<DiskDTO> tablespaces = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();

                Statement st = conn.createStatement();

                ResultSet rs = st.executeQuery(VIEW_TABLESPACES)) {

            DiskDTO item = null;
            DecimalFormat dfmt = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);
            double total = 0d;
            double ocupado = 0d;

            tablespaces = new ArrayList<>();

            double p = 0d;
            while (rs.next()) {

                total = rs.getDouble("total_space");
                ocupado = rs.getDouble("Used_space");
                item = new DiskDTO(rs.getString("Tablespace_Name"), dfmt.format(total), dfmt.format(ocupado),
                        dfmt.format(rs.getDouble("Free_space")));
                p = 100 * ocupado / total;
                setEstatus(item, p);
                item.setPorcentaje(dfmt.format(p));
                tablespaces.add(item);
            }
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return tablespaces;
    }

    @Override
    public List<ResultadosQuery> querysInfoSystem() throws BusinessException {
        try {
            List<ResultadosQuery> listResultadosQuery = new ArrayList<>();

            QueryGEDTO filtro = new QueryGEDTO();
            filtro.setMostrarInfoSystem(Boolean.TRUE);

            List<QueryGEDTO> listQuery = queryGEBusiness.find(filtro);
            List<QueryGEDTO> listQueryNoPeriodo = new ArrayList<>();
            List<QueryGEDTO> listQueryPeriodo = new ArrayList<>();

            if (listQuery != null && !listQuery.isEmpty()) {

                for (QueryGEDTO queryLoop : listQuery) {
                    if (StringUtils.isBlank(queryLoop.getTxtParam()) || !queryLoop.getTxtParam().contains(KEY_COD_PERIODO))
                        listQueryNoPeriodo.add(queryLoop);
                    else
                        listQueryPeriodo.add(queryLoop);
                }

                if (!listQueryPeriodo.isEmpty()) {
                    List<PeriodosBIDTO> listPeriodos = periodosBIBusiness.obtenerPeriodoActual(null);

                    if (listPeriodos != null && !listPeriodos.isEmpty()) {

                        for (PeriodosBIDTO periodosLoop : listPeriodos) {

                            HashMap<String, Object> map = new HashMap<>();
                            map.put(KEY_COD_PERIODO, periodosLoop.getId());
                            map.put(KEY_USER_NAME, contextApp.getUser().getUsername());

                            QueryExecute queryExecute = new QueryExecute(dataSource, listQueryPeriodo, map, utilsMessages);

                            queryExecute.addListener((query, queryInfo, estado) -> {
                                if (queryInfo != null)
                                    listResultadosQuery.add(0, proceso(query, queryInfo, estado, periodosLoop));
                            });

                            queryExecute.run();
                        }
                    }
                }

                if (!listQueryNoPeriodo.isEmpty()) {

                    HashMap<String, Object> map = new HashMap<>();
                    map.put(KEY_USER_NAME, contextApp.getUser().getUsername());

                    QueryExecute queryExecute = new QueryExecute(dataSource, listQueryNoPeriodo, map, utilsMessages);

                    queryExecute.addListener((query, queryInfo, estado) -> {
                        if (queryInfo != null)
                            listResultadosQuery.add(0, proceso(query, queryInfo, estado, null));
                    });

                    queryExecute.run();
                }
            }

            return listResultadosQuery;
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private ResultadosQuery proceso(QueryGEDTO query, QueryInfoDTO queryInfo, int estado, PeriodosBIDTO periodo) {
        ResultadosQuery rsQuery = new ResultadosQuery();

        if (periodo == null)
            rsQuery.setTitulo(StringUtils.trim(query.getName()));
        else
            rsQuery.setTitulo(StringUtils.trim(query.getName()) + " # " + new PeriodosFormatter().asString(periodo));

        rsQuery.setDescription(StringUtils.trim(query.getDescription()));

        if (queryInfo.getError() == 0) {
            if (queryInfo.getDatos() != null) {
                List<ColumnModel> columns = new ArrayList<>();

                for (String key : query.getTxtField().split(",")) {
                    ColumnModel columnModel = new ColumnModel();

                    String[] keySplit = key.split("#");

                    if (keySplit.length == 2) {
                        columnModel.setProperty(keySplit[0].trim().toUpperCase());
                        columnModel.setHeader(keySplit[1].trim());
                    } else {
                        columnModel.setProperty(keySplit[0].trim().toUpperCase());
                        columnModel.setHeader(keySplit[0].trim());
                    }

                    columns.add(columnModel);
                }

                rsQuery.setValue(queryInfo.getDatos());
                rsQuery.setColumn(columns);
                rsQuery.setTexto(null);
            } else {
                rsQuery.setTexto(queryInfo.getMsg());
            }
        } else {
            rsQuery.setTexto(queryInfo.getMsg());
        }

        return rsQuery;
    }

    @Override
    public List<ResultadosQuery> llamadas() throws BusinessException, RuleException, ApiException {
        List<ResultadosQuery> listResultadosQuery = new ArrayList<>();

        QueryGEDTO filterQuery = new QueryGEDTO();

        filterQuery.setMostrarInfoSystem(Boolean.TRUE);

        List<QueryGEDTO> listQuery = queryGEBusiness.find(filterQuery);

        if (listQuery != null && !listQuery.isEmpty()) {

            List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActual(null);

            if (periodos != null && !periodos.isEmpty()) {

                for (PeriodosBIDTO periodo : periodos) {
                    HashMap<String, Object> map = new HashMap<>();

                    map.put(KEY_COD_PERIODO, periodo.getId());

                    QueryExecute queryExecute = new QueryExecute(dataSource, listQuery, map, utilsMessages);

                    queryExecute.addListener((query, queryInfo, estado) -> {
                        if (queryInfo != null)
                            listResultadosQuery.add(0, proceso(query, queryInfo, estado, periodo));
                    });

                    queryExecute.run();
                }
            }
        }

        return listResultadosQuery;
    }

    @Override
    public SystemInfoDTO obtenerInformacionSistema() throws BusinessException, RuleException, ApiException {
        SystemInfoDTO dto = new SystemInfoDTO();
        dto.setDiscos(loadDiskData());
        dto.setTablespaces(loadTableSpaceData());
        dto.setDatosLlamadas(llamadas());
        return dto;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setQueryGEBusiness(IQueryGEBusiness queryGEBusiness) {
        this.queryGEBusiness = queryGEBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
