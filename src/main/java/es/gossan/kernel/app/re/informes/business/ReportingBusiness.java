package es.gossan.kernel.app.re.informes.business;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;
import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.TecnologiaGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.LogReportDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.kernel.app.cc.atributos.business.IGRPImpresionBusiness;
import es.gossan.kernel.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.kernel.app.ge.data.business.ITecnologiaGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.IProvinciaGEBusiness;
import es.gossan.kernel.app.ra.informes.parser.LockReport;
import es.gossan.kernel.app.ra.tarificacion.business.IPlanTarifRABusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.it.external.IExternalFunctionsBusiness;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(propagation = Propagation.SUPPORTS)
public class ReportingBusiness implements IReportingBusiness, Serializable {

    public static final String PARAMETRO_DOMINIO = "DOMINIOS";
    private static final long serialVersionUID = -5318110948360688212L;
    private static final Logger logger = LoggerFactory.getLogger(ReportingBusiness.class);

    @Autowired
    private IContextApp contextApp;

    @Autowired
    private IUtilsMessages utilsMessages;

    @Qualifier("dataSource")
    private DataSource dataSource;

    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ILogReportingBusiness logReportingBusiness;
    private IInformesREBusiness informesREBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IExternalFunctionsBusiness externalFunctionsBusiness;

    private boolean logInformesDDBB;

    public void init() {
        ParamGSDTO param;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOG_INFORMES);
            logInformesDDBB = param != null && !StringUtils.isBlank(param.getValor());
        } catch (BusinessException e) {
            logInformesDDBB = false;
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException, ApiException {
        InputStream is = null;
        File file = null;
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        boolean valido = false;

        List<PeriodosBIDTO> listPeriodos = null;
        List<ItemDTO<Object>> periodos = null;

        List<FormaPagoCODTO> listFormaPago = null;
        List<ItemDTO<Object>> formasPago = null;

        List<GRPImpresionDTO> listGRPImpresion = null;
        List<ItemDTO<Object>> GRPImpresiones = null;

        List<CATClienteDTO> listCATCliente = null;
        List<ItemDTO<Object>> CATClientes = null;

        List<CajasCODTO> listCajas = null;
        List<ItemDTO<Object>> Cajas = null;

        List<LocalidadGEDTO> listLocalidad = null;
        List<ItemDTO<Object>> Localidades = null;

        List<ProvinciaGEDTO> listProvincia = null;
        List<ItemDTO<Object>> Provincias = null;

        List<TecnologiaGEDTO> listTecnologia = null;
        List<ItemDTO<Object>> Tecnologias = null;

        List<PlanTarifRADTO> listPlanTarifario = null;
        List<ItemDTO<Object>> PlanesTarifarios = null;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    List<FieldItemDTO> list = null;
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is, utilsMessages);
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file, utilsMessages);
                    }

                    if (iparser != null) {
                        list = iparser.parserData();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al parsear, el fichero existe?");
                    }

                    if (list != null && !list.isEmpty()) {

                        for (FieldItemDTO fitem : list) {

                            if (fitem.getMode() == FieldTypeParser.COMBO.ordinal()) {// tipo combo

                                if (StringUtils.indexOfIgnoreCase(fitem.getName(), "CODPERIODO") > -1
                                        || StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_PERIODO") > -1) {

                                    if (periodos == null) {
                                        PeriodosBIDTO filtro = new PeriodosBIDTO();
                                        filtro.setIndMostrar(1);
                                        filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                                        periodos = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            periodos.add(new ItemDTO<>(0, ""));
                                        }

                                        listPeriodos = periodosBIBusiness.find(filtro);

                                        if (listPeriodos != null && !listPeriodos.isEmpty()) {
                                            for (PeriodosBIDTO item : listPeriodos) {
                                                periodos.add(new ItemDTO<>(item.getId(),
                                                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                                                String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()),
                                                                sdf.format(item.getFecHasta()))));
                                            }
                                        }
                                    }

                                    fitem.setList(periodos);
                                } else if (StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_FORMAPAGO") > -1) {
                                    if (formasPago == null) {
                                        formasPago = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            formasPago.add(new ItemDTO<>(0, ""));
                                        }

                                        listFormaPago = formaPagoCOBusiness.find(new FormaPagoCODTO());

                                        if (listFormaPago != null && !listFormaPago.isEmpty()) {
                                            for (FormaPagoCODTO item : listFormaPago) {
                                                formasPago.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(formasPago);
                                } else if (StringUtils.equalsIgnoreCase("COD_GRP_IMPRESION", fitem.getName())) {
                                    if (GRPImpresiones == null) {
                                        GRPImpresiones = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            GRPImpresiones.add(new ItemDTO<>(0, ""));
                                        }

                                        listGRPImpresion = grpImpresionBusiness.find(new GRPImpresionDTO());

                                        if (listGRPImpresion != null && !listGRPImpresion.isEmpty()) {
                                            for (GRPImpresionDTO item : listGRPImpresion) {
                                                GRPImpresiones.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(GRPImpresiones);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAT_CLIENTE", fitem.getName())) {
                                    if (CATClientes == null) {
                                        CATClientes = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            CATClientes.add(new ItemDTO<>(0, ""));
                                        }

                                        listCATCliente = catClienteBusiness.find(new CATClienteDTO());

                                        if (listCATCliente != null && !listCATCliente.isEmpty()) {
                                            for (CATClienteDTO item : listCATCliente) {
                                                CATClientes.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(CATClientes);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAJA", fitem.getName())) {
                                    if (Cajas == null) {
                                        Cajas = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Cajas.add(new ItemDTO<>(0, ""));
                                        }

                                        listCajas = cajasCOBusiness.find(new CajasCODTO());

                                        if (listCajas != null && !listCajas.isEmpty()) {
                                            for (CajasCODTO item : listCajas) {
                                                Cajas.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Cajas);
                                } else if (StringUtils.equalsIgnoreCase("COD_LOCALIDAD", fitem.getName())) {
                                    if (Localidades == null) {
                                        Localidades = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Localidades.add(new ItemDTO<>(0, ""));
                                        }

                                        listLocalidad = localidadGEBusiness.find(new LocalidadGEDTO());

                                        if (listLocalidad != null && !listLocalidad.isEmpty()) {
                                            for (LocalidadGEDTO item : listLocalidad) {
                                                Localidades.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Localidades);
                                } else if (StringUtils.equalsIgnoreCase("COD_PROVINCIA", fitem.getName())) {
                                    if (Provincias == null) {
                                        Provincias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Provincias.add(new ItemDTO<>(0, ""));
                                        }

                                        listProvincia = provinciaGEBusiness.find(new ProvinciaGEDTO());

                                        if (listProvincia != null && !listProvincia.isEmpty()) {
                                            for (ProvinciaGEDTO item : listProvincia) {
                                                Provincias.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Provincias);
                                } else if (StringUtils.equalsIgnoreCase("COD_TECNOLOGIA", fitem.getName())) {
                                    if (Tecnologias == null) {
                                        Tecnologias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            Tecnologias.add(new ItemDTO<>(0, ""));
                                        }

                                        listTecnologia = tecnologiaGEBusiness.find(new TecnologiaGEDTO());

                                        if (listTecnologia != null && !listTecnologia.isEmpty()) {
                                            for (TecnologiaGEDTO item : listTecnologia) {
                                                Tecnologias.add(new ItemDTO<>(item.getId(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(Tecnologias);
                                } else if (StringUtils.equalsIgnoreCase("COD_PLAN_TARIFARIO", fitem.getName())) {
                                    if (PlanesTarifarios == null) {
                                        PlanesTarifarios = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            PlanesTarifarios.add(new ItemDTO<>(0, ""));
                                        }

                                        listPlanTarifario = planTarifRABusiness.find(new PlanTarifRADTO());

                                        if (listPlanTarifario != null && !listPlanTarifario.isEmpty()) {
                                            for (PlanTarifRADTO item : listPlanTarifario) {
                                                PlanesTarifarios.add(new ItemDTO<>(item.getCodPlantarif(), item.getName()));
                                            }
                                        }
                                    }

                                    fitem.setList(PlanesTarifarios);
                                }
                            }
                        }
                    }
                    dto.setFieldItem(list);
                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException | RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return dto;
    }

    public String obtenerQuery(ReportingDTO dto) throws BusinessException {
        InputStream is = null;
        File file = null;
        boolean valido = false;
        String query;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is, utilsMessages);
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file, utilsMessages);
                    }
                    if (iparser != null) {
                        query = iparser.parserQuery();
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al parsear, el fichero existe?");
                    }

                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException e) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return query;
    }

    @Override
    @Nullable
    public StreamDTO generarInforme(ReportingDTO dto) throws BusinessException, RuleException, ApiException {
        StreamDTO stream = null;
        if (isDisableSyncReport(dto.getName())) {
            stream = prepararInforme(dto, stream);
        } else {
            synchronized (LockReport.class) {
                stream = prepararInforme(dto, stream);
            }
        }
        return stream;
    }

    private boolean isDisableSyncReport(String reportName) {
        if (StringUtils.isNotEmpty(reportName)
                && (StringUtils.startsWithIgnoreCase(reportName, "PARTE_TRABAJO") || StringUtils.startsWithIgnoreCase(reportName, "RECIBO"))) {
            return true;
        }
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DISABLE_SYNC_REPORTS);
            return param != null && StringUtils.isNotBlank(param.getValor())
                    && ("ALL".equals(param.getValor()) || StringUtils.contains(param.getValor(), reportName));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return false;
    }

    private StreamDTO prepararInforme(ReportingDTO dto, StreamDTO stream) throws BusinessException, RuleException, ApiException {
        ReportingDTO data;
        if (dto != null && !StringUtils.isBlank(dto.getName())) {
            try {
                data = new ReportingDTO();
                data.setName(dto.getName());
                data.setTipo(dto.getTipo());
                InformesREDTO informe = informesREBusiness.findById(new InformesREDTO(dto.getName(), null));
                if (informe != null) {
                    data.setIstream(new ByteArrayInputStream(informe.getInforme().getBytes(StandardCharsets.UTF_8)));
                    data.setFieldItem(ReportingParserFacade.instance.getParser(data.getIstream(), utilsMessages).parserData());

                    setParametrosAndSubinformes(dto, data);

                    stream = genRerportStream(data);
                }
            } catch (ReportingException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
            }

        }
        return stream;
    }

    private void setParametrosAndSubinformes(ReportingDTO dto, ReportingDTO data) throws BusinessException, RuleException, ApiException {
        if (data.getFieldItem() != null && !data.getFieldItem().isEmpty()) {
            InformesREDTO infoFiltro = new InformesREDTO();
            InformesREDTO infovalue = null;
            for (FieldItemDTO item : data.getFieldItem()) {

                if (item.isSubreport()) {
                    logger.info("###> CARGANDO SUBINFORME {}", item.getValue());
                    infoFiltro.setFichero(item.getValue());
                    infovalue = informesREBusiness.findById(infoFiltro);
                    if (infovalue == null || infovalue.getInforme() == null) {
                        logger.info("###> NO EXISTE");
                    } else {
                        item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(StandardCharsets.UTF_8)));
                    }
                } else {
                    setValue(item, dto.getFieldItem());
                }
            }
        }
    }

    private void setValue(FieldItemDTO item, List<FieldItemDTO> list) {
        if (list != null && !list.isEmpty()) {
            for (FieldItemDTO ele : list) {
                if (StringUtils.equals(ele.getName(), item.getName())) {
                    if (ele.getClase() != null && ele.getClase() == InputStream.class) {
                        item.setIs(ele.getIs());
                    } else {
                        item.setValue(ele.getValue());
                    }
                    break;
                }
            }
        }
    }

    public StreamDTO genRerportStream(ReportingDTO dto) throws BusinessException {
        StreamDTO stream = null;
        LogReportDTO log = new LogReportDTO();
        log.setError(1);

        if (dto != null && dto.getIstream() != null && dto.getTipo() != null) {
            try (Connection conn = dataSource.getConnection()) {

                byte[] data = null;

                log.setTxtNombre(dto.getName());
                log.setNumIni(String.valueOf(System.currentTimeMillis()));
                log.setTxtUser(contextApp.getUser().getUsername());
                log.setTipo(Constantes.TipoLogReportingEnum.INFORME);

                anyadirDominio(dto);

                data = ReportingParserFacade.instance.getParser(dto.getIstream(), utilsMessages).generar(conn, dto.getTipo(), dto.getFieldItem());

                if (data != null) {
                    stream = new StreamDTO(data, dto.getTipo().getContentType(), dto.getName());
                }

                log.setError(data != null && data.length > 0 ? 0 : 1);
            } catch (ReportingException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(
                        "Message: " + e.getMessage() + "; Informe: " + (!StringUtils.isBlank(dto.getName()) ? dto.getName() : "No especificado"), e));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } finally {
                try {
                    log.setNumFin(String.valueOf(System.currentTimeMillis()));
                    if (logInformesDDBB) {
                        logReportingBusiness.addTrace(log);
                    } else {
                        logger.info("##### Informe>>  " + log.getTxtNombre() + " # error: " + log.getError() + " # ini: " + log.getNumIni()
                                + " # fin: " + log.getNumFin());
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "ReportingBusiness: generarInforme. Parametros incorrectos.");
        }

        return stream;
    }

    void anyadirDominio(ReportingDTO dto) {
        GosUserDTO gu = contextApp.getUser();
        if (gu != null && gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            if (dto.getFieldItem() == null) {
                dto.setFieldItem(new ArrayList<>());
            }
            StringBuilder sbuild = new StringBuilder();
            for (DomainDTO d : gu.getDominios()) {
                sbuild.append(d.getId()).append(",");
            }

            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {
                dom.setValue(sbuild.substring(0, sbuild.length() - 1));
            } else {
                dom = new FieldItemDTO(888, PARAMETRO_DOMINIO, sbuild.substring(0, sbuild.length() - 1));
                dom.setClase(java.lang.String.class);
                dto.getFieldItem().add(dom);
            }
        } else {// no encuentra usuario.
            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {// si existe a -1
                dom.setValue("-1");
            } else { // si no existe se añade
                dom = new FieldItemDTO(888, PARAMETRO_DOMINIO, "-1");
                dom.setClase(java.lang.String.class);
                dto.getFieldItem().add(dom);
            }
        }

    }

    @Override
    public StreamDTO generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException, ApiException {
        if (externalFunctionsBusiness.isActive()) {
            return externalFunctionsBusiness.generarRecibo(numFactInterno, numFactura);
        } else {
            return generarReciboInforme(numFactInterno, numFactura);
        }
    }

    /**
     * Genera el recibo mediante informes en Datavision o Jasper
     */
    private StreamDTO generarReciboInforme(Long numFactInterno, String numFactura)
            throws ReportingException, RuleException, BusinessException, ApiException {
        ReportingDTO repoDto = new ReportingDTO();
        StreamDTO recibo = null;

        if (numFactInterno != null) {

            InformesREDTO dto = new InformesREDTO();
            CATClienteDTO catcliente = catClienteBusiness.obtenerCatClientePorNumFactInterno(numFactInterno);

            if (catcliente != null && !StringUtils.isBlank(catcliente.getTxtInforme())) {
                dto.setFichero(StringUtils.trim(catcliente.getTxtInforme()));
            } else {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INFORME_RECIBO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    dto.setFichero(param.getValor());
                } else {
                    dto.setFichero("RECIBO.xml");
                }
            }
            dto = informesREBusiness.findById(dto);

            repoDto.setFieldItem(ReportingParserFacade.instance
                    .getParser(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)), utilsMessages).parserData());
            if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                InformesREDTO infoFiltro = new InformesREDTO();
                InformesREDTO infovalue = null;
                for (FieldItemDTO item : repoDto.getFieldItem()) {
                    if (StringUtils.equalsIgnoreCase(item.getName(), "factinterno")) {
                        item.setValue(String.valueOf(numFactInterno));
                    }

                    if (item.isSubreport()) {
                        logger.info("###> CARGANDO SUBINFORME " + item.getValue());
                        infoFiltro.setFichero(item.getValue());
                        infovalue = informesREBusiness.findById(infoFiltro);
                        if (infovalue == null || infovalue.getInforme() == null) {
                            logger.info("###> NO EXISTE");
                        } else {
                            item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(StandardCharsets.UTF_8)));
                        }
                    }
                }
            }
            repoDto.setName(dto.getFichero());
            repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(StandardCharsets.UTF_8)));
            repoDto.setTipo(TipoReportingEnum.PDF);
            recibo = genRerportStream(repoDto);

            if (recibo != null) {
                String fileName = null;
                if (!StringUtils.isBlank(numFactura)) {
                    fileName = "F_" + UtilsEnum.instance.limpiarTexto(numFactura);
                } else {
                    fileName = "F_" + System.currentTimeMillis();
                }
                fileName += TipoReportingEnum.PDF.getExtension();

                recibo.setContentType(TipoReportingEnum.PDF.getContentType());
                recibo.setName(fileName);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_IMPR_RECIBO));
            }
        }
        return recibo;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setLogReportingBusiness(ILogReportingBusiness logReportingBusiness) {
        this.logReportingBusiness = logReportingBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    public final void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public final void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public final void setTecnologiaGEBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        this.tecnologiaGEBusiness = tecnologiaGEBusiness;
    }

    public final void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    public void setExternalFunctionsBusiness(IExternalFunctionsBusiness externalFunctionsBusiness) {
        this.externalFunctionsBusiness = externalFunctionsBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }
}
