package es.gossan.kernel.app.bi.facturacion.business;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.TreeMap;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.EstadoIvaFactura;
import es.gossan.common.dto.app.bi.facturacion.FacturaAbonadoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaSubvencioBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ModoFacturaEnum;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.DatosGeneralesCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessagePasoACobrosDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaBIMapper;
import es.gossan.kernel.app.bi.process.business.IProcessBusiness;
import es.gossan.kernel.app.bi.process.dto.ProcessDTO;
import es.gossan.kernel.app.bi.process.dto.STRegCargos;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICanceladoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IDatosGeneralesCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.it.gosresources.GosResourcesConn;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IModosTrabajoVFBusiness;
import es.gossan.kernel.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.OperationResult;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BonoSocialException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.RangoFechas;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.ssh.ISSHBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaBIBusiness extends AdapterBasicBusiness<FacturaBIDTO, FacturaBIMapper> implements IFacturaBIBusiness {

    public static final String TOKEN_IMP = "///IMP///";
    private static final String CONCEPTOS_ABONO = "conceptos.abono";
    private static final String CONCEPTOS_IND_ORDEN = "conceptos.indOrden";

    private static final long serialVersionUID = -3602068811953034520L;

    private static final Logger logger = LoggerFactory.getLogger(FacturaBIBusiness.class);

    public enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: Solo es posible abonar conceptos de cargo
         */
        ERROR_1001("1001", "Solo es posible abonar conceptos de cargo"), //

        /**
         * Description: Error al ejecutar el paso contable.
         */
        ERROR_1002("1002", "Error al ejecutar el paso contable."), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

        @Override
        public String getLanguageTag() {
            return null;
        }
    }

    private static boolean procesoFacturacionOn = false;
    private static boolean procesoPasoCobrosOn = false;
    private static Object lockProcesosFacturacionActivos = new Object();
    private static Integer procesosFacturacionActivos = 0;
    private static Object lockProcesosPasoCobrosActivos = new Object();
    private static Integer procesosPasoCobrosActivos = 0;

    private transient IContextApp contextApp;
    private transient GosSecurity gosSecurity;
    private IFacturaAbonadoBIBusiness facturaAbonadoBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private ICanceladoCOBusiness canceladoCOBusiness;
    private IImpuestoBIBusiness impuestoBIBusiness;
    private ILogCCBusiness logCCBusiness;
    private transient ICollectionCOBusiness collectionCOBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IDatosGeneralesCOBusiness datosGeneralesCOBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IParamGSBusiness paramGSBusiness;
    private transient IProcessBusiness processBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private transient ISSHBusiness sshBusiness;
    private IMessageMQBusiness messageMQBusiness;
    private transient IBonoSocialBIBusiness bonoSocialBIBusiness;
    private transient GosResourcesConn gosResourcesConn;
    private IModosTrabajoVFBusiness modosTrabajoVFBusiness;
    private IExcepcionesVFBusiness excepcionesVFBusiness;

    @Override
    public void init() {
        // No haemos nada
    }

    @Override
    protected void beforeDelete(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }
        if (dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR));

        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            CollectionsCODTO c = new CollectionsCODTO();
            c.setNumfactinterno(dto.getId());
            collectionCOBusiness.desaplicarFacturaAbono(c);
        }

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA_CONTABILIDAD) //
                && dto.getIndPacontable() != null //
                && dto.getIndPacontable().intValue() != 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_ERROR_CONTABILIDAD));
        }
    }

    @Override
    protected void securityDelete(FacturaBIDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR));

    }

    @Override
    protected void afterDelete(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
        facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
        introCarteraCOBusiness.delete(new IntroCarteraCODTO(dto.getId()));
        carteraCOBusiness.delete(new CarteraCODTO(new FacturaBIDTO(dto.getId())));
        canceladoCOBusiness.delete(new CanceladoCODTO().setNumFacInternoObject(dto.getId()));

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodCliente(String.valueOf(dto.getCodCliente()));
        if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() != 0) {
            logDTO.setDescription(String.format("Factura [ %d ] [EN CONTABILIDAD]", dto.getId()));
        } else {
            logDTO.setDescription(String.format("Factura [ %d ] ", dto.getId()));
        }
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logCCBusiness.create(logDTO);
    }

    private Long numEjecucion() throws BusinessException {
        try {
            return getDao().numEjecucion();
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void actualizarObservaciones(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al actualizar las observaciones, faltan datos.");

        try {
            getDao().actualizarObservaciones(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long facturasProcesadas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);

            return getDao().facturasProcesadas(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);

            return getDao().facturasEnCobroPorPeriodo(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long facturasEnRemesas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);

            return getDao().facturasEnRemesas(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long facturasCanceladas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);

            return getDao().facturasCanceladas(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean comprobarEstadoProceso() {
        return sshBusiness.comprobarEstadoProceso();
    }

    @Override
    public void arrancarProceso() throws RuleException {
        try {
            sshBusiness.arrancarProcesoFactuacion();
        } catch (BusinessException e) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ESTADO_ERROR));
        }
    }

    @Override
    public OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO cliente, List<FacturaConceptoBIDTO> fconceptos,
            ILogCCBusiness.OPERACION operacion) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_FACTURA_INMEDIATA))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        FacturaBIDTO factura = new FacturaBIDTO();
        factura.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
        factura.setFecEmision(new Date());
        cliente = clientesBIBusiness.findById(cliente);
        return crearFactura(cliente, factura, fconceptos, operacion);
    }

    @Override
    public OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO clienteBI, FacturaBIDTO dto, List<FacturaConceptoBIDTO> fconceptos,
            ILogCCBusiness.OPERACION operacion) throws BusinessException, RuleException, ApiException {

        crearFacturaValidar(dto);

        ProcessDTO processDTO = new ProcessDTO();

        crearFacturaPrepararDatos(processDTO, clienteBI, dto);

        List<STRegCargos> cargos = new ArrayList<>();
        processDTO.setCargos(cargos);

        for (FacturaConceptoBIDTO item : fconceptos) {
            cargos.add(new STRegCargos(//
                    item.getCodConcepto(), //
                    item.getNumUnidades(), //
                    item.getImpConcepto(), //
                    null, //
                    null, //
                    null, //
                    item.getDesConcepto(), //
                    new Date()));
        }

        long nunFactInterno = processBusiness.enviarFacturas(processDTO);

        FacturaBIDTO facturaCreada = new FacturaBIDTO(nunFactInterno);
        facturaCreada.setTxtObsFactura(dto.getTxtObsFactura());
        actualizarObservaciones(facturaCreada);

        facturaCreada = findById(new FacturaBIDTO(nunFactInterno));

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_AL_FACTURAR);
        if (param != null && "1".equals(param.getValor())) {
            pasoACobros(new FacturaBIDTO(nunFactInterno));
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(clienteBI.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(operacion.name());
        logcc.setClass(FacturaBIBusiness.class);
        logcc.setDescription(String.format("NUM FACTINT: %s; NUM FACT: %s", facturaCreada.getId(), facturaCreada.getNumFactura()));
        logCCBusiness.create(logcc);

        OperationResult<FacturaBIDTO> operationResult = new OperationResult<>(facturaCreada);

        // Realizamos el paso contable de la factura si procede.
        if (!gosResourcesConn.pasoAContabilidad(operationResult.getResult())) {
            operationResult.addIncident(ClassErrorEnum.ERROR_1002);
        }

        return operationResult;
    }

    @Override
    public OperationResult<FacturaBIDTO> crearAbono(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.GENERAR_ABONO))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        crearAbonoValidar(dto);

        ProcessDTO processDTO = new ProcessDTO();

        crearAbonoPrepararDatos(processDTO, dto);

        List<STRegCargos> cargos = new ArrayList<>();
        processDTO.setCargos(cargos);

        Map<Long, FacturaConceptoBIDTO> mapFacturaConcepto = new TreeMap<>();

        for (FacturaConceptoBIDTO facturaConceptoLoop : dto.getConceptos()) {
            mapFacturaConcepto.put(facturaConceptoLoop.getIndOrden(), facturaConceptoLoop);
        }

        List<FacturaConceptoBIDTO> listFacturaConceptoBD = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));

        FacturaConceptoBIDTO facturaConceptoAAbonar;

        for (FacturaConceptoBIDTO facturaConceptoBDLoop : listFacturaConceptoBD) {

            if (facturaConceptoBDLoop.getTipConcepto().longValue() == TipoConceptoEnum.CARGOS.getValue()) {

                facturaConceptoAAbonar = mapFacturaConcepto.get(facturaConceptoBDLoop.getIndOrden());

                if (facturaConceptoAAbonar != null && facturaConceptoAAbonar.getAbono() != null) {

                    cargos.add(new STRegCargos( //
                            facturaConceptoBDLoop.getCodConcepto(), //
                            1d, //
                            facturaConceptoAAbonar.getAbono(), //
                            null, //
                            null, //
                            null, //
                            StringUtils.isNotBlank(facturaConceptoAAbonar.getDesConcepto()) //
                                    ? facturaConceptoAAbonar.getDesConcepto() //
                                    : facturaConceptoBDLoop.getDesConcepto(), //
                            facturaConceptoAAbonar.getFecValor() != null //
                                    ? facturaConceptoAAbonar.getFecValor() //
                                    : null));
                }
            }
        }

        long nunFactInterno = processBusiness.enviarFacturas(processDTO);

        FacturaBIDTO facturaCreada = findById(new FacturaBIDTO(nunFactInterno));

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_AL_FACTURAR);
        if (param != null && "1".equals(param.getValor())) {
            pasoACobrosAbono(new FacturaBIDTO(nunFactInterno));
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR_ABONO.name());
        logcc.setClass(FacturaBIBusiness.class);
        logcc.setDescription(String.format("NUM FACTINT: %s; NUM FACT: %s", facturaCreada.getId(), facturaCreada.getNumFactura()));
        logCCBusiness.create(logcc);

        OperationResult<FacturaBIDTO> operationResult = new OperationResult<>(facturaCreada);

        // Realizamos el paso contable de la factura si procede.
        if (!gosResourcesConn.pasoAContabilidad(operationResult.getResult())) {
            operationResult.addIncident(ClassErrorEnum.ERROR_1002);
        }

        return operationResult;
    }

    private void crearAbonoValidar(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "id");

        if (dto.getFecEmision() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "fecEmision");

        if (dto.getConceptos() == null || dto.getConceptos().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "conceptos");

        List<FacturaConceptoBIDTO> listConceptosOriginales = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));

        for (FacturaConceptoBIDTO facturaConceptoLoop : dto.getConceptos()) {
            if (facturaConceptoLoop.getIndOrden() == null)
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, CONCEPTOS_IND_ORDEN);

            if (facturaConceptoLoop.getIndOrden() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0008, CONCEPTOS_IND_ORDEN, 0);

            if (StringUtils.isBlank(facturaConceptoLoop.getDesConcepto()))
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "conceptos.desConcepto");

            if (facturaConceptoLoop.getAbono() == null)
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, CONCEPTOS_ABONO);

            if (facturaConceptoLoop.getIndOrden() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0008, CONCEPTOS_ABONO, 0);
        }

        if (!existe(dto))
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0004, "id");

        Map<Long, FacturaConceptoBIDTO> mapConceptosOriginalesPorIndOrden = new HashMap<>();

        for (FacturaConceptoBIDTO facturaConceptoLoop : listConceptosOriginales) {
            mapConceptosOriginalesPorIndOrden.put(facturaConceptoLoop.getIndOrden(), facturaConceptoLoop);
        }

        for (FacturaConceptoBIDTO facturaConceptoLoop : dto.getConceptos()) {

            FacturaConceptoBIDTO facturaConceptoOriginal = mapConceptosOriginalesPorIndOrden.get(facturaConceptoLoop.getIndOrden());

            if (facturaConceptoOriginal == null)
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0009, CONCEPTOS_IND_ORDEN, facturaConceptoLoop.getIndOrden());

            if (!mapConceptosOriginalesPorIndOrden.containsKey(facturaConceptoLoop.getIndOrden()))
                throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0009, CONCEPTOS_IND_ORDEN, facturaConceptoLoop.getIndOrden());

            if (facturaConceptoOriginal.getTipConcepto().longValue() != TipoConceptoEnum.CARGOS.getValue())
                throw new ApiException(ClassIdEnum.CLASS_0014, ClassErrorEnum.ERROR_1001);

        }

        crearAbonoValidarImportes(dto, listConceptosOriginales);
    }

    /**
     * Valida que los importe del abono no sean superiores al de la factura original.<br>
     * Se tiene en cuenta otras facturas de abonos que se hayan realizado previamente.
     * 
     * @param dto
     *            Datos del abono a realizar.
     * @param listConceptosOriginales
     *            Listado de conceptos originales de la factura.
     */
    private void crearAbonoValidarImportes(FacturaBIDTO dto, List<FacturaConceptoBIDTO> listConceptosOriginales)
            throws BusinessException, RuleException, ApiException {
        List<FacturaBIDTO> listAbonos = obtenerAbonos(new FacturaBIDTO().setNumFactref(dto.getId()));

        crearAbonoValidarImporteTotal(dto, listAbonos, listConceptosOriginales);

        crearAbonoValidarImportePorConcepto(dto, listAbonos, listConceptosOriginales);
    }

    /**
     * Valida que el importe total abonado no sea superior al de la factura original.<br>
     * Se tiene en cuenta otras facturas de abonos que se hayan realizado previamente.
     * 
     * @param dto
     *            Datos del abono a realizar.
     * @param listAbonos
     *            Listado de abonos existentes asociados a la factura.
     * @param listConceptosOriginales
     *            Listado de conceptos originales de la factura.
     * @throws RuleException
     *             Informa al usuario de la situación si el importe total abonado es superior al de la factura original.
     */
    private void crearAbonoValidarImporteTotal(FacturaBIDTO dto, List<FacturaBIDTO> listAbonos, List<FacturaConceptoBIDTO> listConceptosOriginales)
            throws BusinessException, RuleException {
        double importeAbonado = 0d;

        if (listAbonos != null && !listAbonos.isEmpty()) {
            for (FacturaBIDTO ab : listAbonos) {
                if (ab.getTotFactura() != null) {
                    importeAbonado += ab.getTotFactura();
                }
            }
        }

        // Creo un MAP de los conceptos a abonar indexado por indOrden
        Map<Long, FacturaConceptoBIDTO> mapCargosAAbonarPorIndOrden = new TreeMap<>();

        for (FacturaConceptoBIDTO facturaConceptoLoop : dto.getConceptos()) {
            mapCargosAAbonarPorIndOrden.put(facturaConceptoLoop.getIndOrden(), facturaConceptoLoop);
        }

        // Divido en IMPUESTOS y CARGOS
        List<FacturaConceptoBIDTO> listImpuestosOriginales = new ArrayList<>();

        Map<Long, FacturaConceptoBIDTO> mapCargosOriginalesAAbonarPorIndOrden = new HashMap<>();

        FacturaConceptoBIDTO cargo;

        for (FacturaConceptoBIDTO facturaConceptoLoop : listConceptosOriginales) {
            if (facturaConceptoLoop.getTipConcepto().longValue() == TipoConceptoEnum.IMPUESTO.getValue()) {
                listImpuestosOriginales.add(facturaConceptoLoop);
            } else if (facturaConceptoLoop.getTipConcepto().longValue() == TipoConceptoEnum.CARGOS.getValue()) {

                cargo = mapCargosAAbonarPorIndOrden.get(facturaConceptoLoop.getIndOrden());

                if (cargo != null && cargo.getAbono() != null) {
                    facturaConceptoLoop.setAbono(cargo.getAbono());
                    mapCargosOriginalesAAbonarPorIndOrden.put(facturaConceptoLoop.getIndOrden(), facturaConceptoLoop);
                }
            }
        }

        // Recorremos los impuestos y para los cargos a abonar calculamos el importe que se abona teniendo en cuenta el impuesto asociado
        if (!listImpuestosOriginales.isEmpty()) {
            double totalImpuesto;
            StringBuilder txtRelacion = new StringBuilder();

            for (FacturaConceptoBIDTO impuestoLoop : listImpuestosOriginales) {

                totalImpuesto = 0d;

                if (!StringUtils.isBlank(impuestoLoop.getTxtRelacion()))
                    txtRelacion.append(impuestoLoop.getTxtRelacion());

                if (!StringUtils.isBlank(impuestoLoop.getTxtRelacion2()))
                    txtRelacion.append(impuestoLoop.getTxtRelacion2());

                if (!StringUtils.isBlank(txtRelacion.toString())) {

                    for (String orden : StringUtils.split(txtRelacion.toString(), Constantes.App.FACTURA_TOKEN_IMP)) {

                        if (!StringUtils.isBlank(orden)) {

                            cargo = mapCargosOriginalesAAbonarPorIndOrden.get(Long.parseLong(StringUtils.trim(orden)));

                            if (cargo != null) {

                                if (cargo.getFlagDto() != null && cargo.getFlagDto().intValue() == 1) {

                                    if (cargo.getIndDebe() != null && cargo.getIndDebe().intValue() == 1) {
                                        totalImpuesto -= cargo.getAbono();
                                    } else {
                                        totalImpuesto += cargo.getAbono();
                                    }
                                } else {
                                    if (cargo.getIndDebe() != null && cargo.getIndDebe().intValue() == 1) {
                                        totalImpuesto += cargo.getAbono();
                                    } else {
                                        totalImpuesto -= cargo.getAbono();
                                    }
                                }

                                mapCargosOriginalesAAbonarPorIndOrden.remove(cargo.getIndOrden()); // todos los procesados se borran
                            }
                        }
                    }

                    // El facturador opera de la siguiente manera.
                    // 1º Calcula el importe del impuesto asociado al importe neto asociado al PrcImpuesto.
                    // 2º Redondea el importe del impuesto asociado al importe neto asociado al PrcImpuesto.
                    // 3º Redondea el importe neto asociado al PrcImpuesto.
                    // 4º Suma el impote neto asociado al PrcImpuesto redondeado con el importe del impuesto asociado al PrcImpueto redondeado.
                    totalImpuesto = (Math.round(totalImpuesto * 100) / 100d) + (Math.round(totalImpuesto * impuestoLoop.getPrcImpuesto()) / 100d);
                    importeAbonado += totalImpuesto;
                }
            }
        }

        // Si mapCargosOriginalesAAbonarPorIndOrden no está vacío, los valores corresponde a los cargos a los que no se le aplica impuesto
        if (!mapCargosOriginalesAAbonarPorIndOrden.isEmpty()) {

            for (FacturaConceptoBIDTO cargoLoop : mapCargosOriginalesAAbonarPorIndOrden.values()) {

                if (cargoLoop.getFlagDto() != null && cargoLoop.getFlagDto().intValue() == 1) {

                    if (cargoLoop.getIndDebe() != null && cargoLoop.getIndDebe().intValue() == 1) {
                        importeAbonado -= cargoLoop.getAbono();
                    } else {
                        importeAbonado += cargoLoop.getAbono();
                    }
                } else {
                    if (cargoLoop.getIndDebe() != null && cargoLoop.getIndDebe().intValue() == 1) {
                        importeAbonado += cargoLoop.getAbono();
                    } else {
                        importeAbonado -= cargoLoop.getAbono();
                    }
                }
            }
        }

        FacturaBIDTO factura = findHeader(dto);

        importeAbonado = (double) Math.round(importeAbonado * 100) / 100;
        factura.setTotFactura((double) Math.round(factura.getTotFactura() * 100) / 100);
        if (importeAbonado > factura.getTotFactura()) {
            DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_CANTIDAD_ABONADA_SUP_FACTURADA,
                    df.format(importeAbonado), df.format(factura.getTotFactura())));
        }
    }

    /**
     * Valida que el importe abonado por cada concepto no sea superior al de la factura original.
     * 
     * @param dto
     *            Datos del abono a realizar.
     * @param listConceptosOriginales
     *            Listado de conceptos originales de la factura.
     * @param listAbonos
     *            Listado de abonos existentes asociados a la factura.
     */
    private void crearAbonoValidarImportePorConcepto(FacturaBIDTO dto, List<FacturaBIDTO> listAbonos,
            List<FacturaConceptoBIDTO> listConceptosOriginales) throws BusinessException, RuleException, ApiException {
        Map<Long, StringBuilder> descripcionPorConcepto = new HashMap<>();
        Map<Long, Double> importeOriginalPorConcepto = new HashMap<>();
        Map<Long, Double> importeAbonadoPorConcepto = new HashMap<>();
        Double importeYaAbonado;
        DecimalFormat df = new DecimalFormat("#.#####");

        // Calculo el importe facturado y abonado por cada concepto
        if (dto.getConceptos() != null && !dto.getConceptos().isEmpty()) {

            Map<Long, FacturaConceptoBIDTO> mapConceptosOriginalesPorIndOrden = new HashMap<>();

            for (FacturaConceptoBIDTO facturaConceptoLoop : listConceptosOriginales) {
                mapConceptosOriginalesPorIndOrden.put(facturaConceptoLoop.getIndOrden(), facturaConceptoLoop);
            }

            for (FacturaConceptoBIDTO facturaConceptoLoop : dto.getConceptos()) {

                FacturaConceptoBIDTO facturaConceptoOriginal = mapConceptosOriginalesPorIndOrden.get(facturaConceptoLoop.getIndOrden());

                if (!descripcionPorConcepto.containsKey(facturaConceptoOriginal.getCodConcepto())) {
                    descripcionPorConcepto.put(facturaConceptoOriginal.getCodConcepto(), new StringBuilder(facturaConceptoLoop.getDesConcepto()));
                } else {
                    descripcionPorConcepto.get(facturaConceptoOriginal.getCodConcepto()).append(" - ").append(facturaConceptoLoop.getDesConcepto());
                }

                if (!importeOriginalPorConcepto.containsKey(facturaConceptoOriginal.getCodConcepto())) {
                    importeOriginalPorConcepto.put(facturaConceptoOriginal.getCodConcepto(), 0d);
                }

                if (!importeAbonadoPorConcepto.containsKey(facturaConceptoOriginal.getCodConcepto())) {
                    importeAbonadoPorConcepto.put(facturaConceptoOriginal.getCodConcepto(), 0d);
                }

                importeAbonadoPorConcepto.replace(facturaConceptoOriginal.getCodConcepto(),
                        importeAbonadoPorConcepto.get(facturaConceptoOriginal.getCodConcepto()) + facturaConceptoLoop.getAbono());

                importeOriginalPorConcepto.replace(facturaConceptoOriginal.getCodConcepto(),
                        importeOriginalPorConcepto.get(facturaConceptoOriginal.getCodConcepto()) + facturaConceptoOriginal.getImpFacturable());
            }

            List<String> messages = new ArrayList<>();

            for (Map.Entry<Long, Double> entry : importeAbonadoPorConcepto.entrySet()) {
                // Realizo la verificación para los conceptos con importe a abonar mayor que cero
                if (entry.getValue() > 0) {
                    importeYaAbonado = crearAbonoValidarImportePorConceptoImporteYaAbonado(entry.getKey(), listAbonos);
                    if ((double) Math.round((importeYaAbonado + entry.getValue()) * 100000)
                            / 100000 > (double) Math.round(importeOriginalPorConcepto.get(entry.getKey()) * 100000) / 100000) {
                        messages.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_IMPORTE_ABONADO_SUP_CONCEPTO,
                                descripcionPorConcepto.get(entry.getKey()).toString(),
                                df.format(importeOriginalPorConcepto.get(entry.getKey()) - importeYaAbonado)));
                    }
                }
            }

            if (!messages.isEmpty())
                throw new RuleException(messages);
        }
    }

    /**
     * Obtiene el importe abonado por el concepto indicado en los abonos existentes asociados a la factura.
     * 
     * @param codConcepto
     * @param listAbonos
     *            Listado de abonos existentes asociados a la factura.
     * @return Importe ya abonado asociado al concepto.
     */
    private double crearAbonoValidarImportePorConceptoImporteYaAbonado(Long codConcepto, List<FacturaBIDTO> listAbonos)
            throws BusinessException, RuleException, ApiException {
        double importeAbonado = 0;
        FacturaConceptoBIDTO facturaConcepto = null;
        List<FacturaConceptoBIDTO> listFacturaConcepto = null;

        // Busco los posibles abonos del concepto en cada uno de los abonos
        for (FacturaBIDTO abonoLoop : listAbonos) {
            facturaConcepto = new FacturaConceptoBIDTO();
            facturaConcepto.setFactura(abonoLoop);
            facturaConcepto.setListConceptos(new ArrayList<>());
            facturaConcepto.getListConceptos().add(codConcepto);

            listFacturaConcepto = facturaConceptoBIBusiness.find(facturaConcepto);

            for (FacturaConceptoBIDTO facturaConceptoLoop : listFacturaConcepto) {
                importeAbonado += facturaConceptoLoop.getImpFacturable();
            }
        }

        return importeAbonado;
    }

    private void crearFacturaPrepararDatos(ProcessDTO processDTO, ClientesBIDTO clienteBI, FacturaBIDTO dto) throws BusinessException {

        Integer modoFactura = ModoFacturaEnum.INMEDIATA.getValue();
        TipoDocumentoEnum tipDocum = null;
        Boolean simulacion = null;

        if (dto.getModoFactura() != null) {
            modoFactura = dto.getModoFactura();
        }

        if (modoFactura != null) {
            if (modoFactura.intValue() == ModoFacturaEnum.INMEDIATA.getValue()) {
                tipDocum = TipoDocumentoEnum.INSTANTANEA;
                simulacion = false;
            } else {
                if (modoFactura.intValue() == ModoFacturaEnum.SIMULACION.getValue()) {
                    tipDocum = TipoDocumentoEnum.INSTANTANEA;
                    simulacion = true;
                } else {
                    if (modoFactura.intValue() == ModoFacturaEnum.PROFORMA.getValue()) {
                        tipDocum = TipoDocumentoEnum.PROFORMA;
                        simulacion = false;
                    } else {
                        if (modoFactura.intValue() == ModoFacturaEnum.NO_FACTURABLE.getValue()) {
                            tipDocum = TipoDocumentoEnum.NO_FACTURABLE;
                            simulacion = false;
                            clienteBI.setNumDiasvenc(-1l);
                        }
                    }
                }
            }
        }

        if (clienteBI.getNumDiasvenc() == null) {
            clienteBI.setNumDiasvenc(0l);
        }

        processDTO.setCodCliente(clienteBI.getCodCliente());
        processDTO.setCodClienteP(clienteBI.getCodClienteP());

        if (dto.getIndFormapago() != null) {
            processDTO.setIndFormaPago(dto.getIndFormapago());
        } else if (clienteBI.getFormapago() != null) {
            processDTO.setIndFormaPago(clienteBI.getFormapago().getId());
        }

        processDTO.setTxtNumFormatoPago(clienteBI.getTxtNumformatopago());
        processDTO.setTxtIndFiscal(clienteBI.getTxtIndfiscal());
        processDTO.setTxtNombre(clienteBI.getTxtNombre());
        processDTO.setTxtApellido(clienteBI.getTxtApellido());
        processDTO.setTxtLastApellido(clienteBI.getTxtLastApellido());
        processDTO.setTxtCalle(clienteBI.getTxtCalle());
        processDTO.setCodPostal(clienteBI.getCodPostal());
        processDTO.setCodProvincia(clienteBI.getLocalidad() != null //
                && clienteBI.getLocalidad().getProvinciaGEDTO() != null //
                        ? clienteBI.getLocalidad().getProvinciaGEDTO().getId() //
                        : null);
        processDTO.setCodLocalidad(clienteBI.getLocalidad() != null //
                ? clienteBI.getLocalidad().getId()//
                : null);
        processDTO.setCodPais(clienteBI.getLocalidad() != null //
                && clienteBI.getLocalidad().getPaisGEDTO() != null //
                        ? clienteBI.getLocalidad().getPaisGEDTO().getId() //
                        : null);
        processDTO.setCodCatImpositiva(clienteBI.getCatImpositiva() != null //
                ? clienteBI.getCatImpositiva().getId() //
                : null);
        processDTO.setIndImpresion(clienteBI.getTipoImpresion() != null //
                ? clienteBI.getTipoImpresion().getId() //
                : null);
        processDTO.setFacturable(true);
        processDTO.setNumDiasVenc(clienteBI.getNumDiasvenc() != null //
                ? String.valueOf(clienteBI.getNumDiasvenc()) //
                : null);
        processDTO.setCodAgrupacion(clienteBI.getAgrupacion() != null //
                ? clienteBI.getAgrupacion().getId() //
                : 0);
        processDTO.setCodCatCliente(clienteBI.getCatCliente() != null //
                ? clienteBI.getCatCliente().getId() //
                : null);
        processDTO.setCodGrpImpresion(clienteBI.getGrpImpresion() != null //
                ? clienteBI.getGrpImpresion().getId() //
                : null);
        processDTO.setTipDocum(tipDocum);
        processDTO.setNumEjecucion(numEjecucion());
        processDTO.setFecEmision(dto.getFecEmision());

        if (dto.getFecVencimiento() != null) {
            processDTO.setFecVencimiento(dto.getFecVencimiento());
        } else {
            if (dto.getFecEmision() != null) {
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(dto.getFecEmision());
                gc.add(Calendar.DAY_OF_YEAR, clienteBI.getNumDiasvenc().intValue());
                processDTO.setFecVencimiento(gc.getTime());
            } else {
                processDTO.setFecVencimiento(null);
            }
        }

        processDTO.setSimulacion(simulacion);
        processDTO.setNumFactura(dto.getNumFactura());

        GosUserDTO gu = contextApp.getUser();

        processDTO.setUsername(gu != null//
                ? gu.getUsername()//
                : "no_indentificado");

        if (dto.getNumSerieBIDTO() != null && dto.getNumSerieBIDTO().getId() != null) {
            processDTO.setCodNumSerie(dto.getNumSerieBIDTO().getId());
        } else if (clienteBI.getNumSerie() != null) {
            processDTO.setCodNumSerie(clienteBI.getNumSerie().getId());
        }
    }

    private void crearAbonoPrepararDatos(ProcessDTO processDTO, FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {

        FacturaBIDTO facturaBD = findHeader(dto);
        ClientesBIDTO clienteBI = clientesBIBusiness.findById(new ClientesBIDTO(facturaBD.getCodCliente()));

        processDTO.setCodCliente(facturaBD.getCodCliente());
        processDTO.setCodClienteP(clienteBI.getCodClienteP());
        processDTO.setIndFormaPago(facturaBD.getIndFormapago());
        processDTO.setTxtNumFormatoPago(facturaBD.getTxtNumformatopago());
        processDTO.setTxtIndFiscal(facturaBD.getTxtIndfiscal());
        processDTO.setTxtNombre(facturaBD.getTxtNombre());
        processDTO.setTxtApellido(facturaBD.getTxtApellido());
        processDTO.setTxtLastApellido(facturaBD.getTxtLastApellido());
        processDTO.setTxtCalle(facturaBD.getTxtCalle());
        processDTO.setCodPostal(facturaBD.getCodPostal());
        processDTO.setCodProvincia(facturaBD.getLocalidad() != null //
                && facturaBD.getLocalidad().getProvinciaGEDTO() != null//
                        ? facturaBD.getLocalidad().getProvinciaGEDTO().getId()//
                        : null);
        processDTO.setCodLocalidad(facturaBD.getLocalidad() != null //
                ? facturaBD.getLocalidad().getId()//
                : null);
        processDTO.setCodPais(facturaBD.getLocalidad() != null //
                && facturaBD.getLocalidad().getPaisGEDTO() != null //
                        ? facturaBD.getLocalidad().getPaisGEDTO().getId()//
                        : null);

        if (facturaBD.getCatImpositiva() != null && facturaBD.getCatImpositiva().getId() != null) {
            processDTO.setCodCatImpositiva(facturaBD.getCatImpositiva().getId());
        } else if ((clienteBI.getCatImpositiva() != null)) {
            processDTO.setCodCatImpositiva(clienteBI.getCatImpositiva().getId());
        }

        processDTO.setIndImpresion(facturaBD.getIndImpresion() != null//
                ? facturaBD.getIndImpresion().longValue()//
                : null);
        processDTO.setFacturable(true);

        if (facturaBD.getTipDocum() != null && facturaBD.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
            processDTO.setNumDiasVenc("-1");
        } else {
            if (dto.getClienteDTO() != null && !StringUtils.isBlank(dto.getClienteDTO().getNumDiasvenc())) {
                processDTO.setNumDiasVenc(dto.getClienteDTO().getNumDiasvenc());
            } else {
                if (clienteBI.getNumDiasvenc() != null) {
                    processDTO.setNumDiasVenc(clienteBI.getNumDiasvenc().toString());
                }
            }
        }

        processDTO.setCodAgrupacion(clienteBI.getAgrupacion() != null //
                ? clienteBI.getAgrupacion().getId() //
                : null);
        processDTO.setCodCatCliente(clienteBI.getCatCliente() != null //
                ? clienteBI.getCatCliente().getId() //
                : null);

        if (facturaBD.getCodGrpimpresion() != null) {
            processDTO.setCodGrpImpresion(facturaBD.getCodGrpimpresion());
        } else if (clienteBI.getGrpImpresion() != null) {
            processDTO.setCodGrpImpresion(clienteBI.getGrpImpresion().getId());
        }

        processDTO.setTipDocum(TipoDocumentoEnum.ABONO);
        processDTO.setNumEjecucion(numEjecucion());
        processDTO.setFecEmision(facturaBD.getFecEmision());

        if (dto.getFecVencimiento() != null) {
            processDTO.setFecVencimiento(facturaBD.getFecVencimiento());
        } else {
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecEmision());
            gc.add(Calendar.DAY_OF_YEAR, Integer.parseInt(processDTO.getNumDiasVenc()));
            processDTO.setFecVencimiento(gc.getTime());
        }

        processDTO.setNumFactInternoAbonar(facturaBD.getId());
        processDTO.setSimulacion(false);

        GosUserDTO gu = contextApp.getUser();

        processDTO.setUsername(gu != null//
                ? gu.getUsername()//
                : "no_indentificado");

        if (dto.getNumSerieBIDTO() != null && dto.getNumSerieBIDTO().getId() != null) {
            processDTO.setCodNumSerie(dto.getNumSerieBIDTO().getId());
        } else if (clienteBI.getNumSerie() != null) {
            processDTO.setCodNumSerie(clienteBI.getNumSerie().getId());
        }
    }

    public void validarPermisos(FacturaBIDTO dto) throws RuleException {

        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.CICLICA.getId()) {
            if (!gosSecurity.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_CICLICA)) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
            }
        } else {
            if (dto.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                if (!gosSecurity.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_OTRAS_LINEAS)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                }
            } else {
                if (dto.getTipDocum().longValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
                    if (!gosSecurity.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_INMEDIATA)) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                    }
                } else {
                    if (dto.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                        if (!gosSecurity.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_ABONO)) {
                            throw new RuleException(
                                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                        }
                    } else {
                        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                            if (!gosSecurity.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_PROFORMA)) {
                                throw new RuleException(
                                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                            } else {
                                if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() > 0) {
                                    throw new RuleException(utilsMessages
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_PROFORMA_EN_CONTABILIDAD));
                                }
                            }
                        } else {
                            // No puede modificar esta factura
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_ERROR));
                        }
                    }
                }
            }
        }
    }

    /*
     * El algoritmo no tiene en cuenta los conceptos de descuentos
     */
    @Override
    public OperationResult<FacturaBIDTO> modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto.getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }

        long linea = 0; // contador de líneas de las facturas
        List<FacturaConceptoBIDTO> corig = null;

        List<FacturaConceptoBIDTO> toDel = null;
        List<FacturaConceptoBIDTO> toUpd = null;
        List<FacturaConceptoBIDTO> toCre = null;
        List<FacturaConceptoBIDTO> descu = null;
        List<FacturaConceptoBIDTO> otros = null;
        List<Long> referenciasDescuentoRel = null; // indicador de orden
        List<FacturaConceptoBIDTO> excentoImpuesto = null;

        validarPermisos(dto);

        // contiene los conceptos de la factura original y antes de volcara en cclog añadiremos los actuales.
        StringBuilder sbuild = new StringBuilder();

        // impuestos
        Map<Long, FacturaConceptoBIDTO> mimpuestos = new HashMap<>();

        excentoImpuesto = new ArrayList<>();

        corig = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));

        toDel = new ArrayList<>();
        toUpd = new ArrayList<>();
        toCre = new ArrayList<>();
        descu = new ArrayList<>(); // conceptos de descuento ya aplicados
        otros = new ArrayList<>(); // guardamos aquellos que entran en los totales y no se modifican.
        referenciasDescuentoRel = new ArrayList<>();

        // preparamos los conceptos a eliminar o actualizar y se calcula la última línea a partir de campo orden
        if (corig != null && !corig.isEmpty()) {
            boolean encontrado = false;
            Long indOrdenTipo3 = 0l;
            FacturaConceptoBIDTO seleccion = null;
            for (FacturaConceptoBIDTO item : corig) {

                sbuild.append("{").append(toStringFacturaConceptos(item)).append("}\n");

                if (item.getIndOrden() != null && linea < item.getIndOrden().longValue()) {
                    linea = item.getIndOrden().longValue();
                }

                // si el concepto es un iva pasamos de él o bien si es un descuento relacionado con otro concpeto (al crear la factura, si aplica un
                // descuento lo quita de imp_factura del concpeto destino del descuento y crea un descuento con el descuento correspondiente.) De este
                // modo evitamos la modificación de conceptos de descuentos ya aplicados sobre el importe de los conceptos.
                if (item.getTipConcepto() != null && (item.getTipConcepto().intValue() == TipoConceptoEnum.CARGOS.getValue()
                        || (item.getTipConcepto().intValue() == TipoConceptoEnum.DESCUENTO.getValue()
                                && (item.getIndOrdenrel() == null || item.getIndOrdenrel().intValue() == 0)))) {

                    if (item.getTipConcepto().intValue() == TipoConceptoEnum.CARGOS.getValue()) {
                        indOrdenTipo3++;
                    }

                    encontrado = false;
                    for (FacturaConceptoBIDTO ele : dto.getConceptos()) {

                        if (item.getIndOrden().equals(ele.getIndOrden())) {
                            encontrado = true;
                            seleccion = ele;

                            if (item.getOptTrafico() != null && item.getOptTrafico() == 1) {
                                // si es de tráfico nos quedamos con la referencia. los de tráfico no se tocan.
                                otros.add(item);
                            } else {
                                // comprobmaos si se ha modificado el servicio, si cambia el código de concepto lo tratamos como uno nuevo.
                                if (item.getCodConcepto().longValue() != ele.getCodConcepto().longValue()) {
                                    // toCre.add(ele); <--- no debmos realizar aquí la inserción xq hay que actualizar datos e iva
                                    ele.setIndOrden(null); // para tratarlo como un concepto nuevo
                                    toDel.add(item);
                                    // hay que eliminar si existiera el descuento asociado
                                    if (item.getTipConcepto().intValue() == TipoConceptoEnum.CARGOS.getValue()) {
                                        referenciasDescuentoRel.add(indOrdenTipo3);
                                    }
                                } else {
                                    if (!StringUtils.equalsIgnoreCase(StringUtils.trim(item.getDesConcepto()), StringUtils.trim(ele.getDesConcepto()))
                                            || !item.getNumUnidades().equals(ele.getNumUnidades())
                                            // condición al cargar de informar el numUnidades a 1
                                            || !item.getImpConcepto().equals(ele.getImpConcepto())) {

                                        // hay que eliminar si existiera el descuento asociado
                                        if (item.getTipConcepto().intValue() == TipoConceptoEnum.CARGOS.getValue()
                                                && (!item.getNumUnidades().equals(ele.getNumUnidades())
                                                        || !item.getImpConcepto().equals(ele.getImpConcepto()))) {
                                            referenciasDescuentoRel.add(indOrdenTipo3);
                                        }
                                        ele.setImpFacturable(ele.getNumUnidades() * ele.getImpConcepto());
                                        // si es de descuento actualiazamos val dto
                                        if (ele.getTipDto() != null && ele.getTipDto().intValue() == 1) {
                                            ele.setValDto(ele.getImpFacturable());
                                        }
                                        toUpd.add(ele);
                                    } else {
                                        otros.add(ele);
                                    }
                                }
                            }
                            break; // comprobamos que exista cada línae aunque se haya modificado.
                        }
                    }

                    if (!encontrado) {
                        toDel.add(item);
                        // hay que eliminar si existiera el descuento asociado
                        if (item.getTipConcepto().intValue() == TipoConceptoEnum.CARGOS.getValue()) {
                            referenciasDescuentoRel.add(indOrdenTipo3);
                        }
                    } else {

                        if (impuestoBIBusiness.obtenerImpuestoConcepto(
                                new ImpuestoBIDTO(item.getCodConcepto()).setCodCatImpositivaObject(dto.getCatImpositiva().getId())
                                        .setCodZonaImpositivaObject(dto.getLocalidad().getProvinciaGEDTO().getId())) == null) {
                            if (seleccion != null) {
                                item.setImpConcepto(seleccion.getImpConcepto());
                                item.setImpFacturable(seleccion.getImpFacturable());
                                item.setNumUnidades(seleccion.getNumUnidades());
                            }
                            excentoImpuesto.add(item);
                        }

                    }

                } else {
                    if (item.getTipConcepto().intValue() == TipoConceptoEnum.IMPUESTO.getValue()) {
                        mimpuestos.put(item.getCodConcepto(), item);
                    } else {
                        descu.add(item);
                    }
                }
            }
        }

        // Elim los descuentos asociados a un conepto modificado en cod, unidades o importe o bien eliminado
        if (referenciasDescuentoRel != null && !referenciasDescuentoRel.isEmpty()) {
            FacturaConceptoBIDTO descuento = null;
            boolean encontrado = false;
            for (Long idOrdenRel : referenciasDescuentoRel) {
                encontrado = false;
                if (descu != null && !descu.isEmpty()) {
                    for (FacturaConceptoBIDTO item : descu) {
                        encontrado = item.getIndOrdenrel() != null;
                        if (encontrado && item.getIndOrdenrel().equals(idOrdenRel)) {
                            descuento = item;
                            break;
                        }
                    }
                }
                if (encontrado) {
                    descu.remove(descuento);
                    toDel.add(descuento);
                }
            }
        }

        // limpiamos de los iva los concpetos a eliminar
        if (toDel != null && !toDel.isEmpty()) {
            for (FacturaConceptoBIDTO item : toDel) {
                for (Entry<Long, FacturaConceptoBIDTO> ele : mimpuestos.entrySet()) {
                    // eliminamos la relación si no la tiene no hacemos nada
                    ele.getValue()
                            .setTxtRelacion(StringUtils.replace(ele.getValue().getTxtRelacion(),
                                    Constantes.App.FACTURA_TOKEN_IMP + String.valueOf(item.getIndOrden()) + Constantes.App.FACTURA_TOKEN_IMP,
                                    Constantes.App.FACTURA_TOKEN_IMP));
                    ele.getValue().setTxtRelacion(
                            ele.getValue().getTxtRelacion().replaceFirst("(" + Constantes.App.FACTURA_TOKEN_IMP + item.getIndOrden() + ")$", ""));
                }
            }
        }

        // si el impuesto está vacío a eliminar.
        if (!mimpuestos.isEmpty()) {

            List<Entry<Long, FacturaConceptoBIDTO>> itemToDelSet = new ArrayList<>();
            for (Entry<Long, FacturaConceptoBIDTO> ele : mimpuestos.entrySet()) {
                if (StringUtils.isBlank(ele.getValue().getTxtRelacion())) {
                    itemToDelSet.add(ele);
                    toDel.add(ele.getValue());
                }
            }
            for (Entry<Long, FacturaConceptoBIDTO> entry : itemToDelSet) {
                // no se puede borrar dentro por jodemos el iterador
                mimpuestos.remove(entry.getKey());
            }
        }

        // preparamos los conceptos a crear, a tener encuentra si existe iva sino buscarlo y añadir el nuevo concepto.
        ConceptosBIDTO concepto = null;
        ImpuestoBIDTO impuesto = null;
        FacturaConceptoBIDTO fconcepto = null;

        for (FacturaConceptoBIDTO item : dto.getConceptos()) {
            if (item.getIndOrden() == null) {

                item.setIndOrden(++linea);

                item.setFactura(dto);
                item.setImpFacturable(item.getImpConcepto().doubleValue() * item.getNumUnidades().longValue());

                item.setCodTipllamada(0l);
                concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(item.getCodConcepto()));
                item.setTipConcepto(concepto.getTipConcepto()); // 3 o 2 dependiendo si es bonificacion o descuento.
                item.setCodProducto(
                        (concepto.getProducto() != null && concepto.getProducto().getId() != null) ? concepto.getProducto().getId().intValue()
                                : null);
                item.setCodAbonado(0l);
                item.setIndFacturable(1);
                item.setFecValor(new Date());
                item.setFecEfectividad(new Date());
                if (dto.getLocalidad() != null && dto.getLocalidad().getProvinciaGEDTO() != null) {
                    item.setCodProvincia(dto.getLocalidad().getProvinciaGEDTO().getId());
                } else {
                    item.setCodProvincia(null);
                }

                // impuesto.setCodZonaImpositiva(item.getCodZonaimpositiva() !=null ? item.getCodZonaimpositiva() : dto.getCatImpositiva() )
                impuesto = impuestoBIBusiness.obtenerImpuestoConcepto(new ImpuestoBIDTO(concepto.getId())
                        .setCodCatImpositivaObject(dto.getCatImpositiva().getId()).setCodZonaImpositivaObject(item.getCodProvincia()));

                if (impuesto != null) {
                    item.setCodZonaimpositiva(impuesto.getCodZonaImpositiva());
                    item.setCodGrpservicio(impuesto.getCodGRPServicio());
                } else {
                    List<GRPServicioConceptoDTO> grp = grpServicioConceptoBusiness
                            .find(new GRPServicioConceptoDTO().setIDConceptoObject(concepto.getId()).setSinFechaObject(Boolean.TRUE));
                    if (grp == null || grp.isEmpty()) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                "Falta grupo de servicios para el concepto: " + concepto.getId());
                    }
                    item.setCodGrpservicio(grp.get(0).getGrupoServicio().getId());
                    item.setCodZonaimpositiva(0l);
                    excentoImpuesto.add(item);
                }

                // Caso que sea un concepto de descuento.
                if (concepto.getTipConcepto().longValue() == TipoConceptoEnum.DESCUENTO.getValue()) {
                    item.setFlagDto(1);
                    item.setValDto(item.getImpFacturable());
                    item.setNumUnidades(0d);
                } else {
                    item.setFlagDto(0);
                    item.setValDto(0d);
                    item.setPrcImpuesto(0d);
                }
                item.setFlagImpto(0);
                item.setTipImpuesto(0l);
                item.setPrcImpuesto(0d);
                item.setIndOrdenrel(0l);
                item.setIndFactura(1);
                item.setIndCobros(1);
                item.setIndContable(1);
                item.setCodConceptorel(0l);
                if (item.getOptCargos() == null || item.getOptCargos().intValue() < 0) {
                    item.setOptCargos(1); // referencia para q el proceso sepa quien lo crea
                }
                // cargo
                if (concepto.getIndDebe() != null && concepto.getIndDebe().intValue() == 1) {
                    item.setIndDebe(1);
                } else {
                    // Bonificacion
                    item.setIndDebe(0);
                }
                item.setOptServicios(0);
                item.setOptAbonos(0);
                item.setOptTrafico(0);
                item.setTxtRelacion(null);
                item.setFecDesde(null);
                item.setFecHasta(null);
                item.setFecSistema(new Date());

                if (impuesto != null) {
                    // Comprobamos si existe el iva, si no lo creamos
                    if (mimpuestos.containsKey(impuesto.getCodConcepto())) {
                        fconcepto = mimpuestos.get(impuesto.getCodConcepto());
                        fconcepto.setTxtRelacion(fconcepto.getTxtRelacion() + Constantes.App.FACTURA_TOKEN_IMP + String.valueOf(item.getIndOrden()));
                    } else {
                        fconcepto = new FacturaConceptoBIDTO();
                        fconcepto.setFactura(dto);
                        fconcepto.setIndOrden(-1l); // le ponemos los id despues
                        fconcepto.setCodConcepto(impuesto.getCodConcepto());
                        fconcepto.setCodTipllamada(0l);
                        fconcepto.setTipConcepto(TipoConceptoEnum.IMPUESTO.getValue().longValue());
                        concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(impuesto.getCodConcepto()));
                        fconcepto.setDesConcepto(concepto.getName());
                        fconcepto.setCodProducto(
                                (concepto.getProducto() != null && concepto.getProducto().getId() != null) ? concepto.getProducto().getId().intValue()
                                        : null);
                        fconcepto.setImpConcepto(0.0);
                        fconcepto.setCodAbonado(0l);
                        fconcepto.setNumUnidades(0d);
                        fconcepto.setIndFacturable(1);
                        fconcepto.setFecValor(new Date());
                        fconcepto.setFecEfectividad(new Date());
                        fconcepto.setImpFacturable(item.getImpFacturable()); // será necesario actualizarlo despues en el calculo final
                        if (dto.getLocalidad() != null && dto.getLocalidad().getProvinciaGEDTO() != null) {
                            fconcepto.setCodProvincia(dto.getLocalidad().getProvinciaGEDTO().getId());
                        } else {
                            fconcepto.setCodProvincia(null);
                        }
                        fconcepto.setCodZonaimpositiva(impuesto.getCodZonaImpositiva());

                        List<GRPServicioConceptoDTO> lgrpcto = grpServicioConceptoBusiness
                                .find(new GRPServicioConceptoDTO().setIDConceptoObject(impuesto.getCodConcepto()).setSinFechaObject(Boolean.TRUE));
                        if (lgrpcto != null && !lgrpcto.isEmpty()) {
                            fconcepto.setCodGrpservicio(lgrpcto.get(0).getGrupoServicio().getId());
                        } else {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                    "No se pudo indentificar el grupo de servicio del impuesto: " + impuesto.getCodImpuesto());
                        }
                        fconcepto.setFlagDto(0);
                        fconcepto.setValDto(0d);
                        fconcepto.setFlagImpto(1);
                        fconcepto.setTipImpuesto(impuesto.getCodTipImpuesto());
                        fconcepto.setPrcImpuesto(impuesto.getNumPRCImpuesto());
                        fconcepto.setIndOrdenrel(0l);
                        fconcepto.setIndFactura(1);
                        fconcepto.setIndCobros(1);
                        fconcepto.setIndContable(1);
                        fconcepto.setCodConceptorel(0l);
                        fconcepto.setOptCargos(0);
                        fconcepto.setOptServicios(0);
                        fconcepto.setOptAbonos(0);
                        fconcepto.setOptTrafico(0);
                        fconcepto.setIndDebe(1);
                        fconcepto.setTxtRelacion(Constantes.App.FACTURA_TOKEN_IMP + String.valueOf(item.getIndOrden()));
                        fconcepto.setFecDesde(null);
                        fconcepto.setFecHasta(null);
                        fconcepto.setFecSistema(new Date());
                        toCre.add(fconcepto);
                        mimpuestos.put(fconcepto.getCodConcepto(), fconcepto);
                    }
                }
                toCre.add(item);
            }
        }

        // Calculo de totales..
        BigDecimal neto = BigDecimal.ZERO;
        BigDecimal totalNeto = BigDecimal.ZERO;
        BigDecimal totalImpuesto = BigDecimal.ZERO;
        BigDecimal totalDescuento = BigDecimal.ZERO;

        String[] sorden = null;
        Long orden = null;
        boolean encontrado;
        FacturaConceptoBIDTO fconcep = null;
        for (Entry<Long, FacturaConceptoBIDTO> item : mimpuestos.entrySet()) {
            if (!StringUtils.isBlank(item.getValue().getTxtRelacion())) {
                sorden = item.getValue().getTxtRelacion().split(Constantes.App.FACTURA_TOKEN_IMP);
                for (String so : sorden) {
                    if (!StringUtils.isBlank(so)) {
                        orden = Long.parseLong(so);
                        encontrado = false;

                        // buscar en los altas nuevas.
                        for (FacturaConceptoBIDTO fc : toCre) {
                            encontrado = orden.equals(fc.getIndOrden());
                            if (encontrado) {
                                fconcep = fc;
                                break;
                            }
                        }

                        // buscar en los modificados
                        if (!encontrado) {
                            for (FacturaConceptoBIDTO fc : toUpd) {
                                encontrado = orden.equals(fc.getIndOrden());
                                if (encontrado) {
                                    fconcep = fc;
                                    break;
                                }
                            }
                        }

                        // buscar en los no modificados
                        if (!encontrado) {
                            for (FacturaConceptoBIDTO fc : otros) {
                                encontrado = orden.equals(fc.getIndOrden());
                                if (encontrado) {
                                    fconcep = fc;
                                    break;
                                }
                            }
                        }

                        if (encontrado) {
                            // suma
                            if (fconcep.getIndDebe() != null && fconcep.getIndDebe().intValue() == 1) {
                                neto = neto.add(BigDecimal.valueOf(fconcep.getImpFacturable()));
                            } else {
                                neto = neto.subtract(BigDecimal.valueOf(fconcep.getImpFacturable()));
                                totalDescuento = totalDescuento.add(BigDecimal.valueOf(fconcep.getImpFacturable()));
                            }
                        }
                    }
                }
                totalNeto = totalNeto.add(neto);
                // neto pasa a ser el porcentaje de impuesto, ya no lo necesitamos.
                neto = neto.multiply(BigDecimal.valueOf(item.getValue().getPrcImpuesto() / 100));
                item.getValue().setImpFacturable(neto.doubleValue());
                item.getValue().setImpConcepto(item.getValue().getImpFacturable());
                totalImpuesto = totalImpuesto.add(neto);
                neto = BigDecimal.ZERO;
            }
        }

        if (excentoImpuesto != null && !excentoImpuesto.isEmpty()) {
            for (FacturaConceptoBIDTO ele : excentoImpuesto) {
                if (ele.getIndDebe() != null && ele.getIndDebe().intValue() == 1) {
                    totalNeto = totalNeto.add(BigDecimal.valueOf(ele.getImpFacturable()));
                } else {
                    totalNeto = totalNeto.subtract(BigDecimal.valueOf(ele.getImpFacturable()));
                    totalDescuento = totalDescuento.add(BigDecimal.valueOf(ele.getImpFacturable()));
                }
            }
        }

        Double totFacturaViejo = dto.getTotFactura(); // almacenamos el valor de la factura viejo para verificar si tenemos que dejarla en cobros o
                                                      // quitarla
        dto.setTotNeto(totalNeto.setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        dto.setAcumIva(totalImpuesto.setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        dto.setTotFactura(dto.getTotNeto() + dto.getAcumIva());
        dto.setTotPagar(dto.getTotFactura());

        // Sumamos los descuentos ya aplicados.
        if (descu != null && !descu.isEmpty()) {
            for (FacturaConceptoBIDTO d : descu) {
                totalDescuento = totalDescuento.add(BigDecimal.valueOf(d.getImpFacturable()));
            }
        }
        dto.setAcumDescuento(totalDescuento.setScale(2, RoundingMode.HALF_EVEN).doubleValue());

        if (!totFacturaViejo.equals(dto.getTotFactura())) {
            // si está en cobros la sacamos...
            // / 1 paso a cobros , 2 amortización deuda (abono)
            if (dto.getIndPacobros() != null && dto.getIndPacobros().intValue() > 0) {
                try {
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();
                    intro.setFactura(new FacturaBIDTO());
                    intro.getFactura().setId(dto.getId());
                    introCarteraCOBusiness.delete(intro);

                    CarteraCODTO cartera = new CarteraCODTO();
                    cartera.setFactura(new FacturaBIDTO());
                    cartera.getFactura().setId(dto.getId());
                    this.carteraCOBusiness.delete(cartera);

                    CanceladoCODTO cancelado = new CanceladoCODTO();
                    cancelado.setNumFacInterno(dto.getId());
                    this.canceladoCOBusiness.delete(cancelado);

                    dto.setIndPacobros(0);
                } catch (RuleException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }

        } else {
            String titular = StringUtils.trim(dto.getName());
            if (!StringUtils.isBlank(dto.getTxtApellido())) {
                titular += " " + StringUtils.trim(dto.getTxtApellido());
            }
            if (!StringUtils.isBlank(dto.getTxtLastApellido())) {
                titular += " " + StringUtils.trim(dto.getTxtLastApellido());
            }
            introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).addNumFactura(dto.getNumFactura()));
            carteraCOBusiness.updateCambioFactura(
                    new CarteraCODTO(new FacturaBIDTO(dto.getId())).setNumFactura(dto.getNumFactura()).setTxtTitularObject(titular));
            canceladoCOBusiness
                    .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));
        }

        // eliminar conceptos
        if (toDel != null && !toDel.isEmpty()) {
            for (FacturaConceptoBIDTO item : toDel) {
                item.setFactura(dto);
                facturaConceptoBIBusiness.delete(item);
            }
        }

        // modificar conceptos
        if (toUpd != null && !toUpd.isEmpty()) {
            for (FacturaConceptoBIDTO item : toUpd) {
                item.setFactura(dto);
                facturaConceptoBIBusiness.modificarConcepto(item);
            }
        }

        long lineaBaseIva = linea;
        // crear conceptos. los creamos antes xsi creamos algun iva
        if (toCre != null && !toCre.isEmpty()) {
            for (FacturaConceptoBIDTO item : toCre) {
                if (item.getIndOrden().longValue() < 0) { // los impuestos van al final
                    item.setIndOrden(++linea);
                }
                item.setFactura(dto);
                facturaConceptoBIBusiness.create(item);
            }
        }

        // modificar iva
        if (mimpuestos != null && !mimpuestos.isEmpty()) {
            for (Entry<Long, FacturaConceptoBIDTO> item : mimpuestos.entrySet()) {
                if (item.getValue().getIndOrden() != null && item.getValue().getIndOrden() >= lineaBaseIva) {
                    item.getValue().setIndOrdenNuevo(item.getValue().getIndOrden());
                } else {
                    item.getValue().setIndOrdenNuevo(++linea);
                }
                item.getValue().setFactura(dto);
                facturaConceptoBIBusiness.modificarConcepto(item.getValue());
            }
        }

        // modificar
        try {
            if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() == 1) {
                dto.setIndPacontable(2);
            }
            if (dto.getIndLibroIva() != null && dto.getIndLibroIva().intValue() == EstadoIvaFactura.ENVIADO_SII.getValue()) {
                dto.setIndLibroIva(EstadoIvaFactura.MODIFICADO_SII.getValue());
            }
            dto.setIndModificada(1);
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR_FACTURA.name());
        logcc.setClass(FacturaBIBusiness.class);

        if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() == 2) {
            DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
            logcc.setDescription(" [" + dto.getId() + "] " + " - MODIFICACION DE FACTURA EN CONTABILIDAD. IMP_ANT/ IMP_ACT: "
                    + (totFacturaViejo != null ? df.format(totFacturaViejo) : null) + " / "
                    + (dto.getTotFactura() != null ? df.format(dto.getTotFactura()) : null));
        } else {
            DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
            logcc.setDescription(" [" + dto.getId() + "] " + " -  IMP_ANT/ IMP_ACT: " + (totFacturaViejo != null ? df.format(totFacturaViejo) : null)
                    + " / " + (dto.getTotFactura() != null ? df.format(dto.getTotFactura()) : null));
        }

        // detalle
        logcc.setTxtDetalle("<CPTOS_ANT>\n" + sbuild.toString() + "</CPTOS_ANT>");

        corig = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));
        sbuild = new StringBuilder();
        if (corig != null && !corig.isEmpty()) {
            for (FacturaConceptoBIDTO c : corig) {
                sbuild.append("{").append(toStringFacturaConceptos(c)).append("}\n");
            }
        }
        logcc.setTxtDetalle(logcc.getTxtDetalle() + "\n<CPTOS_ACT>\n" + sbuild.toString() + "</CPTOS_ACT>");

        logCCBusiness.create(logcc);

        OperationResult<FacturaBIDTO> operationResult = new OperationResult<>(findById(dto));

        // Realizamos el paso contable de la factura si procede.
        if (!gosResourcesConn.pasoAContabilidad(operationResult.getResult())) {
            operationResult.addIncident(ClassErrorEnum.ERROR_1002);
        }

        return operationResult;
    }

    private String toStringFacturaConceptos(FacturaConceptoBIDTO dto) {
        if (dto == null) {
            return "";
        }

        StringBuilder sbuild = new StringBuilder();

        sbuild.append(String.valueOf(dto.getIndOrden())).append(";");
        sbuild.append(String.valueOf(dto.getCodConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getTipConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getNumUnidades())).append(";");
        sbuild.append(String.valueOf(dto.getImpConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getImpFacturable())).append(";");
        sbuild.append(String.valueOf(dto.getCodTipllamada())).append(";");
        sbuild.append(String.valueOf(dto.getFlagDto())).append(";");
        sbuild.append(String.valueOf(dto.getValDto())).append(";");
        sbuild.append(String.valueOf(dto.getTipDto())).append(";");
        sbuild.append(String.valueOf(dto.getFlagImpto())).append(";");
        sbuild.append(String.valueOf(dto.getTipImpuesto())).append(";");
        sbuild.append(String.valueOf(dto.getPrcImpuesto())).append(";");
        sbuild.append(String.valueOf(dto.getIndOrdenrel())).append(";");
        sbuild.append(String.valueOf(dto.getIndFactura())).append(";");
        sbuild.append(String.valueOf(dto.getIndCobros())).append(";");
        sbuild.append(String.valueOf(dto.getIndContable())).append(";");
        sbuild.append(String.valueOf(dto.getCodConceptorel())).append(";");
        sbuild.append(String.valueOf(dto.getOptCargos())).append(";");
        sbuild.append(String.valueOf(dto.getOptServicios())).append(";");
        sbuild.append(String.valueOf(dto.getOptAbonos())).append(";");
        sbuild.append(String.valueOf(dto.getOptTrafico())).append(";");
        sbuild.append(String.valueOf(dto.getIndDebe())).append(";");
        sbuild.append(String.valueOf(dto.getTxtRelacion())).append(";");

        return sbuild.toString();
    }

    @Override
    public OperationResult<FacturaBIDTO> modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            getDao().actualizarDatosFactura(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).addNumFactura(dto.getNumFactura()));
        carteraCOBusiness.updateCambioFactura(new CarteraCODTO(new FacturaBIDTO(dto.getId())).setNumFactura(dto.getNumFactura())
                .setTxtTitularObject(StringUtils.trim(dto.getTxtNombre())
                        + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                        + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : "")));
        canceladoCOBusiness
                .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR_FACTURA.name());
        logcc.setClass(FacturaBIBusiness.class);
        logcc.setDescription("FACTURA [" + dto.getId() + "]");
        logCCBusiness.create(logcc);

        OperationResult<FacturaBIDTO> operationResult = new OperationResult<>(findById(dto));

        // Realizamos el paso contable de la factura si procede.
        if (!gosResourcesConn.pasoAContabilidad(operationResult.getResult())) {
            operationResult.addIncident(ClassErrorEnum.ERROR_1002);
        }

        return operationResult;
    }

    @Override
    public Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().obtenerTipoDocumento(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    @Override
    public FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            dto = getDao().findHeader(dto);

            if (bonoSocialBIBusiness.isActive()) {
                aplicarBonoSocialAFactura(bonoSocialBIBusiness.getBonoSocial(dto.getCodCliente()), dto, false);
            }

            return dto;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void aplicarBonoSocialAFactura(BonoSocial bonoSocial, FacturaBIDTO factura, boolean listarSubvenciones) {
        if (bonoSocialIsAplicableAFactura(bonoSocial, factura)) {
            factura.setTotPagar(Math.round((factura.getTotPagar() - bonoSocial.calculaImporteSobreTotalAPagar(factura.getTotPagar())) * 100) / 100d);

            if (listarSubvenciones) {
                factura.setSubvenciones(new ArrayList<>());
                factura.getSubvenciones().add(new FacturaSubvencioBIDTO(bonoSocial.getDescripcion(), bonoSocial.getCantidad()));
            }
        }
    }

    private boolean bonoSocialIsAplicableAFactura(BonoSocial bonoSocial, FacturaBIDTO factura) {
        return bonoSocial != null && TipoDocumentoEnum.inverse(factura.getTipDocum()).equals(TipoDocumentoEnum.CICLICA)
                && bonoSocial.esAplicable(new RangoFechas(factura.getFecVencimiento(), factura.getFecVencimiento()));
    }

    @Override
    public void deleteAbono(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }
        if (dto == null || dto.getId() == null || dto.getTipDocum() == null || dto.getTotFactura() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan datos: revisar numfactinterno, tipdocum, total factura");
        }

        if (dto.getTipDocum() == TipoDocumentoEnum.ABONO.getId()) {
            // CASO 1: El abono no está en cobros.
            if (dto.getIndPacobros() == null || dto.getIndPacobros().intValue() == 0) {
                try {
                    facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                    facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                    doDelete(dto);
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                }
            } else {
                // CASO 2 : Abono en cobro, aquí se presentan varios casos..

                // Obtener registro de co_intro_cartera
                IntroCarteraCODTO abono = null;
                List<IntroCarteraCODTO> movimientos = introCarteraCOBusiness.find(new IntroCarteraCODTO(dto.getId()));
                if (movimientos != null && !movimientos.isEmpty()) {
                    if (movimientos.size() == 1) {
                        abono = movimientos.get(0);
                    } else {
                        for (IntroCarteraCODTO ele : movimientos) {
                            if (ele.getCodOrigenIntro() != null && ele.getCodOrigenIntro().longValue() == 1) {
                                abono = ele;
                            } else {
                                if (ele.getIndDesaplicado() == null || ele.getIndDesaplicado().longValue() != 1) {
                                    throw new RuleException(
                                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_ABONO_PAGO_PDTE,
                                                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTRO_CARTERA_ORIGEN
                                                            + CodigoProcesoPagoEnum.fromValue(ele.getCodOrigenIntro().intValue()).getValue()));
                                }
                            }
                        }
                    }
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            new Exception("No se encontró el paso a cobros: " + UtilsEnum.instance.toStringObject(dto)));
                }

                List<CanceladoCODTO> deudaCancelada = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(abono.getCodIntroCartera()));

                // CASO 2.1: El abono no ha cancelado ninguna factura.
                if (deudaCancelada == null || deudaCancelada.isEmpty()) {
                    CarteraCODTO c = new CarteraCODTO();
                    c.setId(abono.getCodIntroCartera());
                    carteraCOBusiness.deleteByIntroCartera(c);
                    introCarteraCOBusiness.delete(abono);
                    facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                    facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                    try {
                        doDelete(dto);
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                    }

                } else {

                    // CASO 2.2: El abono ha canelado totalmente la factura sobre la que se hace.
                    if (dto.getTotFactura().equals(abono.getImpHaber()) && deudaCancelada.size() == 2) {
                        CanceladoCODTO pagoCancel = null;
                        CanceladoCODTO abCancel = deudaCancelada.get(0);
                        if (abCancel.getNumFacInterno().equals(dto.getId())) {
                            pagoCancel = deudaCancelada.get(1);
                        } else {
                            pagoCancel = abCancel;
                            abCancel = deudaCancelada.get(1);

                        }

                        IntroCarteraCODTO pasoAcobros = introCarteraCOBusiness
                                .findById(new IntroCarteraCODTO().setCodIntroCarteraObject(pagoCancel.getCodIntroCartera()));
                        CarteraCODTO cartera = null;

                        cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(pagoCancel.getCodIntroCartera()), false);
                        if (cartera != null && cartera.getId() != null) {
                            if (abono.getImpHaber() != null && abono.getImpHaber().doubleValue() > 0) {
                                if (cartera.getImpDebe() != null && cartera.getImpDebe().doubleValue() > 0) {
                                    // si hay debe el abono suma
                                    cartera.setImpDebe(cartera.getImpDebe() + abono.getImpHaber());
                                    cartera.setImpHaber(0d);
                                } else {
                                    // si hay haber el abono resta y hay que calcular
                                    double total = cartera.getImpHaber() - abono.getImpHaber();
                                    if (total > 0) {
                                        cartera.setImpHaber(total);
                                        cartera.setImpDebe(0d);
                                    } else {
                                        cartera.setImpDebe(Math.abs(total));
                                        cartera.setImpHaber(0d);
                                    }
                                }
                            } else {
                                // este caso solo se daría en caso de ser un abono sobre un la factura que saliera a devolver al cliente.
                                // si no hay haber hay debe

                                if (cartera.getImpHaber() != null && cartera.getImpHaber().doubleValue() > 0) {
                                    cartera.setImpDebe(cartera.getImpDebe() + abono.getImpDebe());
                                    cartera.setImpHaber(0d);
                                } else {
                                    double total = cartera.getImpDebe() - abono.getImpDebe();
                                    if (total > 0) {
                                        cartera.setImpDebe(total);
                                        cartera.setImpHaber(0d);
                                    } else {
                                        cartera.setImpDebe(0d);
                                        cartera.setImpHaber(Math.abs(total));
                                    }
                                }
                            }
                            cartera.setImpSaldo(null);
                            carteraCOBusiness.updateDevolucion(cartera);
                        } else {

                            cartera = new CarteraCODTO();

                            cartera.setId(pagoCancel.getCodIntroCartera());
                            cartera.setFactura(pasoAcobros.getFactura());

                            cartera.setCodAbonado(pasoAcobros.getCodAbonado());
                            cartera.setCodCentremi(pagoCancel.getCodCentremi());
                            cartera.setCodCliente(pasoAcobros.getCodCliente());
                            cartera.setCodConcepto(pagoCancel.getCodConcepto());
                            cartera.setFecAntiguedad(pasoAcobros.getFecIntro());
                            cartera.setFecGeneracion(new Date());
                            cartera.setFecVencimiento(new Date());
                            cartera.setFecEfectividad(new Date());
                            cartera.setImpDebe(pagoCancel.getImpDebe() != null ? pagoCancel.getImpDebe() : 0d);
                            cartera.setImpHaber(0d);
                            cartera.setImpSaldo(cartera.getImpDebe());
                            cartera.setIndFormapago(pasoAcobros.getIndFormapago());
                            cartera.setIndRemesaExpres(null);
                            cartera.setTipDocum(pasoAcobros.getTipDocum());
                            cartera.setTxtNumformatopago(pasoAcobros.getTxtNumformatopago());
                            cartera.setTxtTitular(StringUtils.trim(dto.getTxtNombre())
                                    + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                                    + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : ""));
                            carteraCOBusiness.create(cartera);
                        }

                        // LA BORRAMOS DE COBROS
                        carteraCOBusiness.delete(new CarteraCODTO(new FacturaBIDTO(abono.getFactura().getId())));
                        introCarteraCOBusiness.delete(abono);
                        canceladoCOBusiness.delete(pagoCancel);
                        canceladoCOBusiness.delete(abCancel);

                        // LA BORRAMOS DE FACTURACIÓN
                        facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                        facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                        try {
                            doDelete(dto);
                        } catch (Exception ex) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                        }
                    }
                    // CASO 2.3: El abono no ha realizado una cancelación total de la factura sobre la que se hace o bien ha cancelado parcial/
                    // totalmente
                    // otra factura.
                    // --- no hacemos nada.
                }

            }

            LogCCDTO logDTO = new LogCCDTO();
            logDTO.setCodCliente(String.valueOf(dto.getCodCliente()));
            logDTO.setDescription("Factura [ " + dto.getId() + " ] [ABONO]");
            logDTO.setClass(this.getClass());
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
            logCCBusiness.create(logDTO);
        }
    }

    @Override
    public boolean validarDescargaFactura(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        Long result = null;
        try {
            GosUserDTO gu = contextApp.getUser();
            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 3452353736665350703L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return gu.getDominios();
                }
            };

            BeanUtils.copyProperties(f, dto);

            result = getDao().validarDescargaFactura(f);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return result != null && result.longValue() > 0;
    }

    @Override
    public List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);

        try {
            GosUserDTO gu = contextApp.getUser();
            FacturaBIDTO f = new FacturaBIDTO() {

                private static final long serialVersionUID = 5595546947526582767L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return gu.getDominios();
                }
            };

            BeanUtils.copyProperties(f, dto);

            List<FacturaBIDTO> list = getDao().findSearch(f);

            if (bonoSocialBIBusiness.isActive() && list != null) {
                for (FacturaBIDTO facturaLoop : list) {
                    aplicarBonoSocialAFactura(bonoSocialBIBusiness.getBonoSocial(facturaLoop.getCodCliente()), facturaLoop, false);
                }
            }

            return list;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().obtenerFacturaPorPeriodo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * 
     * @param dto
     *            factura a modificar.
     * @param cliente
     *            cliente destino
     */
    @Override
    public void cambioCliente(FacturaBIDTO factura, ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {

        if (factura.getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }

        List<CanceladoCODTO> cancelado = canceladoCOBusiness.find(new CanceladoCODTO().setNumFacInternoObject(factura.getId()));
        if (cancelado == null || cancelado.isEmpty()) {
            List<CarteraCODTO> cartera = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(factura.getId())));
            if (cartera == null || cartera.isEmpty() || cartera.size() == 1) {
                if (cartera == null || cartera.isEmpty() || cartera.get(0).getImpSaldo().doubleValue() == factura.getTotFactura().doubleValue()) {
                    if (cartera != null && !cartera.isEmpty()) {
                        // Sacar de cobros.
                        try {
                            IntroCarteraCODTO intro = new IntroCarteraCODTO();
                            intro.setFactura(new FacturaBIDTO());
                            intro.getFactura().setId(factura.getId());
                            introCarteraCOBusiness.delete(intro);

                            this.carteraCOBusiness.delete(cartera.get(0));
                        } catch (RuleException e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                        }
                    }

                    factura.setIndPacobros(0);
                    factura.setCodCliente(cliente.getId());

                    factura.setTxtNombre(cliente.getTxtNombre());
                    factura.setTxtApellido(cliente.getTxtApellido());
                    factura.setTxtLastApellido(cliente.getTxtLastApellido());
                    factura.setTxtIndfiscal(cliente.getTxtIndfiscal());
                    DireccionCCDTO direccion = null;

                    for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                        if (item.getDireccion().getTipoDireccion() != null && item.getDireccion().getTipoDireccion().getId() != null
                                && item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                            direccion = item.getDireccion();
                            break;
                        }
                    }

                    if (direccion != null) {
                        factura.setTxtPais(direccion.getLocalidad().getPaisGEDTO().getName());
                        factura.setTxtProvincia(direccion.getLocalidad().getProvinciaGEDTO().getName());
                        factura.setTxtLocalidad(direccion.getLocalidad().getName());
                        factura.setTxtCalle(direccion.getTxtFormatoCalle());
                        factura.setCodPostal(direccion.getCodPostal());
                        factura.setLocalidad(direccion.getLocalidad());
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Cliente sin dirección de facturación.");
                    }

                    try {
                        getDao().actualizarCambioCliente(factura);
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                    }

                } else {
                    // No se puede realizar el cambio de cliente, el importe de cartera no coincide con el total de la factura.
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_IMPORTE));
                }
            } else {
                // No se puede cambia de cliente la factura, hay más de un movimiento en cartera.
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_MOV));
            }
        } else {
            // No se puede cambiar una factura con un pago total o parcial
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_DEUDA_CANCELADA));
        }
    }

    @Override
    public void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException, RuleException {
        Objects.requireNonNull(dto, "dto");
        Objects.requireNonNull(dto.getId(), "dto.id");

        if (dto.getIndPacobros() == 1)
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));

        try {
            getDao().actualizarPorDatosActuales(dto);

            introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).addNumFactura(dto.getNumFactura()));
            carteraCOBusiness.updateCambioFactura(new CarteraCODTO(dto).setTxtTitularObject(StringUtils.trim(dto.getTxtNombre())
                    + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                    + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : "")));
            canceladoCOBusiness
                    .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getNumFactref() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().obtenerAbonos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void actualizarPasoACobros(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            if (dto.getIndPacobros() == null)
                dto.setIndPacobros(Constantes.Facturas.EN_COBRO);
            getDao().actualizarPasoACobros(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al actualizar fecha envio.");
        }
        try {
            getDao().actualizarFechaEnvio(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al actualizar fecha envio.");
        }
        try {
            getDao().actualizarB2BrouterInvoiceId(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().obtenerFacturaDelAbono(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * Pasa un abono a cobro al crearse. Se implementa para mantener la compatibilidad con la funcionalidad del binario. Si tiene activo
     * PASO_COBRO_AL_FACTURAR pasa a cobro automáticamente, en otro caso, si existe la factura origen en cartera y su importe es igual o mayor al del
     * abono se pasá a cobro y se amortiza.
     * 
     * @throws ApiException
     */
    @Override
    public void pasoACobrosAbono(FacturaBIDTO dto) throws BusinessException, ApiException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_AL_FACTURAR);
            boolean pasoCobro = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor());

            FacturaBIDTO abono = findHeader(dto);
            if (abono != null && abono.getTipDocum() != null && abono.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                // deuda factura origen
                CarteraCODTO deudaFacturaOrigen = null;

                List<CarteraCODTO> listaCartera = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(abono.getNumFactref())));
                if (listaCartera != null && !listaCartera.isEmpty() && listaCartera.size() == 1) {
                    deudaFacturaOrigen = listaCartera.get(0);
                }

                if (!pasoCobro && abono.getNumFactref() != null && deudaFacturaOrigen != null) {
                    pasoCobro = Math.abs(Math.round(deudaFacturaOrigen.getImpDebe() * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)) >= Math
                            .abs(Math.round(abono.getTotFactura() * GosFormatter.Numerics.Redondeo.DOS_DECIMALES));
                }

                if (pasoCobro) {
                    moverFacturaACobros(abono, new Date());

                    if (deudaFacturaOrigen != null) {
                        CollectionsCODTO c = new CollectionsCODTO();
                        c.setCodCliente(deudaFacturaOrigen.getCodCliente());
                        c.setNumfactinterno(deudaFacturaOrigen.getFactura().getId());
                        c.setNumFact(deudaFacturaOrigen.getFactura().getNumFactura());
                        c.setTipDocum(deudaFacturaOrigen.getTipDocum());
                        c.setCodIntroCartera(deudaFacturaOrigen.getId());
                        c.setSoloAbonoFactura(Boolean.TRUE);
                        collectionCOBusiness.amortizar(c);
                    }

                    LogCCDTO logcc = new LogCCDTO();
                    logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
                    logcc.setCodAbonado(null);
                    logcc.setTxtOperacion(ILogCCBusiness.OPERACION.PASO_COBRO_CREAR_ABONO.name());
                    logcc.setClass(FacturaBIBusiness.class);
                    logcc.setDescription("PASO A COBRO ABONO [" + dto.getId() + "]");
                    logCCBusiness.create(logcc);
                }
            }

        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
        }
    }

    @Override
    public void pasoACobros(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        this.pasoACobros(dto, new Date());
    }

    @Override
    public void pasoACobros(FacturaBIDTO dto, Date fechaGeneracion) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(dto, "dto");

        try {
            if (dto.getId() != null) {
                if (!gosSecurity.tienePermiso(GosPermisosEnum.PASO_COBROS_FACTURA))
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

                pasarFacturaACobros(getDao().findHeader(dto), fechaGeneracion);

            } else {
                if (!gosSecurity.tienePermiso(GosPermisosEnum.PASO_COBRO))
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

                synchronized (FacturaBIBusiness.class) {
                    pasoACobrosCiclo(dto);
                }
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Pasa a cobro todas las facturas de un derminado ciclo.
     */
    private void pasoACobrosCiclo(FacturaBIDTO dto) throws SQLException, GossanMapperException, BusinessException, RuleException, ApiException {
        Objects.requireNonNull(dto.getCodPeriodo(), "dto");
        Objects.requireNonNull(dto.getCodPeriodo(), "dto.codPeriodo");

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(null);
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(ILogCCBusiness.OPERACION.PASO_COBRO.name());
        logcc.setClass(FacturaBIBusiness.class);
        logcc.setDescription(String.format("INICIO PASO A COBRO ID [%s] PERIODO [%s]", Thread.currentThread().getId(), dto.getCodPeriodo()));
        logcc.setTxtDetalle(String.format("#periodo:%s#cliente:%s#codClienteDesde:%s#codClienteHasta:%s", dto.getCodPeriodo(),
                dto.getCodCliente() != null ? dto.getCodCliente() : StringUtils.EMPTY,
                dto.getCodClienteDesde() != null ? dto.getCodClienteDesde() : StringUtils.EMPTY,
                dto.getCodClienteHasta() != null ? dto.getCodClienteHasta() : StringUtils.EMPTY));
        logCCBusiness.create(logcc);

        FacturaBIDTO filter = new FacturaBIDTO();
        filter.setIndPacobros(0);
        filter.setCodPeriodo(dto.getCodPeriodo());
        filter.setCodCliente(dto.getCodCliente());
        filter.setCodClienteDesde(dto.getCodClienteDesde());
        filter.setCodClienteHasta(dto.getCodClienteHasta());

        List<FacturaBIDTO> listadoFactura = getDao().obtenerFacturaPorPeriodo(filter);

        if (listadoFactura != null && !listadoFactura.isEmpty()) {
            for (FacturaBIDTO f : listadoFactura) {
                try {
                    pasarFacturaACobros(f, new Date());
                } catch (Exception e) {
                    logcc.setDescription(String.format("ERROR PASO A COBRO ID [%s] PERIODO [%s] FACTURA ID [%s] FACTURA NÚMERO [%s]",
                            Thread.currentThread().getId(), dto.getCodPeriodo(), f.getId(), f.getNumFactura()));
                    logcc.setTxtDetalle(e.getMessage());
                    logCCBusiness.create(logcc);

                    logger.error(logcc.getDescription(), e);
                }
            }
        }

        logcc.setTxtDetalle(null);
        logcc.setDescription(String.format("FIN PASO A COBRO ID [%s] PERIODO [%s]", Thread.currentThread().getId(), dto.getCodPeriodo()));
        logCCBusiness.create(logcc);
    }

    /**
     * Pasa una factura a cobro. Crear el primer movimiento en co_intro_cartera en introduce la deuda en cartera.
     */
    private CarteraCODTO moverFacturaACobros(FacturaBIDTO factura, Date fechaGeneracion) throws BusinessException, ApiException {
        CarteraCODTO cartera = null;
        TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(factura.getTipDocum());
        if (tdoc.equals(TipoDocumentoEnum.INSTANTANEA) || tdoc.equals(TipoDocumentoEnum.CICLICA)
                || tdoc.equals(TipoDocumentoEnum.OTRA_LINEA_FACTURACION) || tdoc.equals(TipoDocumentoEnum.ABONO)) {
            try {
                IntroCarteraCODTO intro = null;
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_MODIFICA_TIPDOCUM);
                if (param != null //
                        && !StringUtils.isBlank(param.getValor()) //
                        && factura.getTipDocum() != null && factura.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                    factura.setTipDocum(TipoDocumentoEnum.CICLICA.getId());
                }

                intro = crearIntroCartera(factura);
                introCarteraCOBusiness.create(intro);
                cartera = carteraCOBusiness.create(crearCartera(intro, factura, fechaGeneracion));
                factura.setIndPacobros(Constantes.Facturas.EN_COBRO);
                getDao().actualizarPasoACobros(factura);

                createMessagePasoACobros(factura);

            } catch (RuleException | SQLException | GossanMapperException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Tipo no soportado");
        }
        return cartera;
    }

    /**
     * Geenra el movimiento de paso a cobro en co_intro_cartera, en la gestión de cobro trabajmos solo con dos decimales
     * 
     * @param factura
     * @return
     */
    private IntroCarteraCODTO crearIntroCartera(FacturaBIDTO factura) {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodAbonado(null);
        intro.setCodCabeceraCaja(null);
        intro.setCodCliente(factura.getCodCliente());
        intro.setCodIncidencia(null);
        intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PASO_COBROS.getValue());
        intro.setCodRemesa(null);
        intro.setFactura(factura);
        intro.setFecDesaplicacion(null);
        intro.setFecIntro(new Date());
        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            intro.setImpDebe(0d);
            intro.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                    / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
            intro.setImpImporte(intro.getImpHaber());
        } else {
            if (factura.getTotFactura() >= 0) {
                intro.setImpDebe((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                        / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                intro.setImpHaber(0d);
                intro.setImpImporte(intro.getImpDebe());
            } else {
                intro.setImpDebe(0d);
                intro.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                        / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                intro.setImpImporte(intro.getImpHaber());
            }
        }
        intro.setIndContable(null);
        intro.setIndDesaplicado(0l);
        intro.setIndFormapago(factura.getIndFormapago());

        String nombre = "";
        if (!StringUtils.isBlank(factura.getTxtNombre())) {
            nombre = StringUtils.trim(factura.getTxtNombre());
        }
        if (!StringUtils.isBlank(factura.getTxtApellido())) {
            nombre = nombre + " " + StringUtils.trim(factura.getTxtApellido());
        }
        if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
            nombre = nombre + " " + StringUtils.trim(factura.getTxtLastApellido());
        }
        intro.setTxtTitular(nombre);
        intro.setIndRefinanciacion(0l);
        intro.setTipDocum(factura.getTipDocum());
        intro.setTxtFicheroConta(null);
        intro.setTxtNumformatopago(factura.getTxtNumformatopago());
        intro.setTxtObservaciones(null);
        //
        return intro;
    }

    /***
     * A partir de una factura y el paso a cobro genera la deuda.
     */
    private CarteraCODTO crearCartera(IntroCarteraCODTO item, FacturaBIDTO factura, Date fechaGeneracion) {
        CarteraCODTO cartera = new CarteraCODTO();

        cartera.setId(item.getCodIntroCartera());
        cartera.setCodCliente(factura.getCodCliente());
        cartera.setCodAbonado(null);
        cartera.setFactura(factura);
        cartera.setTipDocum(factura.getTipDocum());
        cartera.setCodCentremi(null);
        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            cartera.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                    / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
            cartera.setImpSaldo(cartera.getImpHaber());
        } else {
            if (factura.getTotFactura() >= 0) {
                cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                cartera.setImpDebe((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                        / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                cartera.setImpHaber(0d);
                cartera.setImpSaldo(cartera.getImpDebe());
            } else {
                cartera.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
                cartera.setImpDebe(0d);
                cartera.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                        / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                cartera.setImpSaldo(cartera.getImpHaber());
            }
        }
        cartera.setFecEfectividad(new Date());
        cartera.setFecAntiguedad(new Date());
        cartera.setFecVencimiento(factura.getFecVencimiento());
        cartera.setFecGeneracion(fechaGeneracion);

        cartera.setTxtTitular(item.getTxtTitular());
        if (StringUtils.isBlank(cartera.getTxtTitular())) {
            if (!StringUtils.isBlank(factura.getTxtNombre())) {
                cartera.setTxtTitular(StringUtils.trim(factura.getTxtNombre()));
            }
            if (!StringUtils.isBlank(factura.getTxtApellido())) {
                cartera.setTxtTitular(cartera.getTxtTitular() + " " + StringUtils.trim(factura.getTxtApellido()));
            }
            if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
                cartera.setTxtTitular(cartera.getTxtTitular() + " " + StringUtils.trim(factura.getTxtLastApellido()));
            }
        }

        cartera.setIndFormapago(factura.getIndFormapago());
        cartera.setTxtNumformatopago(factura.getTxtNumformatopago());

        return cartera;
    }

    /**
     * Pasa una factura a cobro. Si no es un abono y se ha configurado la factura se pagará automáticamente, si no se paga se intenta amortizar.
     */
    private void pasarFacturaACobros(FacturaBIDTO factura, Date fechaGeneracion) throws BusinessException, ApiException, RuleException {
        Objects.requireNonNull(factura, "factura");
        Objects.requireNonNull(factura.getId(), "factura.id");
        Objects.requireNonNull(factura.getCodCliente(), "factura.codCliente");
        Objects.requireNonNull(factura.getNumFactura(), "factura.numFactura");
        Objects.requireNonNull(factura.getFecVencimiento(), "factura.fecVencimiento");
        Objects.requireNonNull(factura.getIndFormapago(), "factura.indFormapago");
        Objects.requireNonNull(factura.getTotPagar(), "factura.totPagar");
        Objects.requireNonNull(factura.getTipDocum(), "factura.tipDocum");

        try {
            TipoDocumentoEnum tipoDocumento = TipoDocumentoEnum.inverse(factura.getTipDocum());

            // Si la factura está ya en cobro finalizamos el proceso
            if (factura.getIndPacobros() != null && factura.getIndPacobros().intValue() >= 1)
                return;

            // Solo se pueden pasar a cobros las facturas inmediatas, cíclicas y abonos
            if (tipoDocumento.equals(TipoDocumentoEnum.NOTA_DEBITO) //
                    || tipoDocumento.equals(TipoDocumentoEnum.OTRA_LINEA_FACTURACION)//
                    || tipoDocumento.equals(TipoDocumentoEnum.NO_FACTURABLE)//
                    || tipoDocumento.equals(TipoDocumentoEnum.PROFORMA))
                return;

            // Creamos el log
            LogCCDTO logcc = new LogCCDTO();
            logcc.setCodCliente(String.valueOf(factura.getCodCliente()));
            logcc.setCodAbonado(null);
            logcc.setTxtOperacion(ILogCCBusiness.OPERACION.PASO_COBRO.name());
            logcc.setClass(FacturaBIBusiness.class);
            logcc.setDescription(String.format("PASO A COBRO ID [%s] FACTURA ID [%s] FACTURA NÚMERO [%s]", Thread.currentThread().getId(),
                    factura.getId(), factura.getNumFactura()));
            logCCBusiness.create(logcc);

            pasarFacturaACobrosVeriFactu(factura);

            CarteraCODTO cartera = moverFacturaACobros(factura, fechaGeneracion);

            // Si es un abono finalizamos aquí el proceso
            if (tipoDocumento.equals(TipoDocumentoEnum.ABONO))
                return;

            boolean pagoCobrado = false;

            // Damos la factura por pagada si el sistema está configurado para ello y la forma de pago no es bancaria
            List<DatosGeneralesCODTO> list = datosGeneralesCOBusiness.findAll(null);
            if (list != null //
                    && !list.isEmpty() //
                    && list.get(0).getIndPagoManualCobrado() != null //
                    && list.get(0).getIndPagoManualCobrado().intValue() == 1) {

                FormaPagoCODTO fpago = formasPagoCOBusiness.findById(new FormaPagoCODTO(factura.getIndFormapago()));

                if (fpago.getIndPagoCobrado() != null //
                        && fpago.getIndPagoCobrado().intValue() == 1 //
                        && fpago.getCodN19() != null //
                        && fpago.getCodN19() == FormaPagoCOCodN19Enum.NO_ES_N19) {

                    pagoCobrado = true;

                    Double importePago;

                    if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                        importePago = Math.abs(cartera.getImpHaber()) * -1;
                    } else {
                        importePago = cartera.getImpDebe();
                    }

                    pasarFacturaACobrosPago(cartera.getId(), //
                            cartera.getCodCliente(), //
                            cartera.getIndFormapago(), //
                            cartera.getTxtNumformatopago(), //
                            cartera.getTipDocum(), //
                            importePago, //
                            cartera.getFactura(), //
                            CodigoProcesoPagoEnum.PAGO_MANUAL);
                }
            }

            if (!pagoCobrado) {
                ParamGSDTO paramSubvencionSerie = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SUBVENCION_COD_SERIE);
                ParamGSDTO paramSubvencionSerieMetodoPagoPasoCobroPago = paramGSBusiness
                        .obtenerParametro(FinalParamGSEnum.SUBVENCION_METODO_PAGO_PASO_COBRO_PAGO);

                if (paramSubvencionSerie != null //
                        && paramSubvencionSerieMetodoPagoPasoCobroPago != null //
                        && cartera.getFactura() != null//
                        && cartera.getFactura().getNumSerieBIDTO() != null//
                        && cartera.getFactura().getNumSerieBIDTO().getId() != null//
                        && cartera.getFactura().getNumSerieBIDTO().getId() == Long.parseLong(paramSubvencionSerie.getValor())) {

                    Double importePago;
                    if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                        importePago = cartera.getFactura().getTotNeto() * -1;
                    } else {
                        importePago = cartera.getFactura().getTotNeto();
                    }

                    pasarFacturaACobrosPago(cartera.getId(), //
                            cartera.getCodCliente(), //
                            cartera.getIndFormapago(), //
                            cartera.getTxtNumformatopago(), //
                            cartera.getTipDocum(), //
                            importePago, //
                            cartera.getFactura(), //
                            CodigoProcesoPagoEnum.fromValue(Integer.parseInt(paramSubvencionSerieMetodoPagoPasoCobroPago.getValor())));
                }

                if (bonoSocialBIBusiness.tipoDocumentoPermitido(tipoDocumento)) {

                    BonoSocial bonoSocial = bonoSocialBIBusiness.getBonoSocial(cartera.getCodCliente());

                    if (bonoSocial != null && bonoSocial.esAplicable(new RangoFechas(factura.getFecVencimiento(), factura.getFecVencimiento()))) {

                        pasarFacturaACobrosPago(cartera.getId(), //
                                cartera.getCodCliente(), //
                                cartera.getIndFormapago(), //
                                cartera.getTxtNumformatopago(), //
                                cartera.getTipDocum(), //
                                bonoSocial.calculaImporteSobreTotalAPagar(factura.getTotPagar()), //
                                cartera.getFactura(), //
                                bonoSocial.getCodigoProcesoPago());
                    }
                }

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESACTIVAR_AMORTIZACION_EN_PAGO_MANUAL);
                if (param == null || !StringUtils.equals("1", param.getValor())) {
                    CollectionsCODTO c = new CollectionsCODTO();
                    c.setCodCliente(cartera.getCodCliente());
                    c.setNumfactinterno(cartera.getFactura().getId());
                    c.setNumFact(cartera.getFactura().getNumFactura());
                    c.setTipDocum(factura.getTipDocum());
                    c.setCodIntroCartera(cartera.getId());
                    collectionCOBusiness.amortizar(c);
                }
            }
        } catch (BonoSocialException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void pasarFacturaACobrosPago(Long codCartera, Long codCliente, Long indFormaPago, String txtNumformatopago, Long codTipDocum,
            Double importe, FacturaBIDTO factura, CodigoProcesoPagoEnum codigoProcesoPago) throws BusinessException, RuleException, ApiException {
        CollectionsCODTO c = new CollectionsCODTO();
        c.setCodCliente(codCliente);
        c.setCodFormaPago(indFormaPago);
        c.setTxtFormaPago(txtNumformatopago);
        if (factura != null) {
            c.setNumfactinterno(factura.getId());
            c.setNumFact(factura.getNumFactura());
        }
        c.setCodtipdocum(codTipDocum != null ? codTipDocum.intValue() : null);
        c.setImporte(importe);
        c.setFecCargo(new Date());
        c.setFecIntro(new Date());
        c.setRealizaPago(3);
        c.setCodProceso(codigoProcesoPago.getValue());
        c.setCodIntroCartera(codCartera);
        c.setCheckBloqueaoCliente(Boolean.FALSE);
        collectionCOBusiness.vfnPagos(c);
    }

    @Override
    public List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecEmisionDesde() == null || dto.getFecEmisionHasta() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().facturasFormatoM340(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecEmisionDesde() == null || dto.getFecEmisionHasta() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            getDao().actualizarFacturasFormatoM340(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().facturasFormatoSII(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Long totalFacturasFormatoSII(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().totalFacturasFormatoSII(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public int actualizarFacturasLibroIva(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        try {
            return getDao().actualizarFacturasLibroIva(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws BusinessException {
        try {
            return getDao().totalesFacturas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public boolean facturacionCiclica(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException {
        synchronized (FacturaBIBusiness.class) {
            if (!isActiveProcFacturacion() && !isActiveProcCobro())
                return facturacionCiclicaMultiProceso(factura, simulacion);
            else
                return false;
        }
    }

    @Override
    public boolean isActiveProcFacturacion() {
        synchronized (lockProcesosFacturacionActivos) {
            return procesoFacturacionOn;
        }
    }

    @Override
    public boolean isActiveProcCobro() {
        synchronized (lockProcesosPasoCobrosActivos) {
            return procesoPasoCobrosOn;
        }
    }

    private boolean existe(FacturaBIDTO dto) throws BusinessException {
        try {
            Long existe = getDao().existe(dto);
            return existe != null && existe > 0;
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean facturacionCiclicaMultiProceso(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException {
        int error = -1;
        String params = "";

        procesoFacturacionON();

        if (gosSecurity.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE_SIM)
                && !gosSecurity.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE)) {
            simulacion = true;
        }

        List<String> list = paramsFacturador(factura, simulacion);
        params = list.toString();
        try {
            error = sshBusiness.ejecutarComando(FinalParamGSEnum.BI_CLIENTESTART, list.toArray(new String[list.size()]));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } finally {
            procesoFacturacionOFF();
        }

        try {
            procesoPasoCobrosON();

            logFacturacion(factura.getNomUsuarora(), simulacion, params);

            if (!simulacion && factura.getIndPacobros() != null && factura.getIndPacobros().intValue() == 1 && factura.getCodPeriodo() != null) {
                pasoACobrosCiclo(factura);
            }
        } catch (SQLException | GossanMapperException | RuleException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        } finally {
            procesoPasoCobrosOFF();
        }

        // error=0 no hay error, otro valor error en la ejecución del proceso.
        return error == 0;
    }

    private List<String> paramsFacturador(FacturaBIDTO factura, boolean simulacion) {
        List<String> list = new ArrayList<>();
        list.add("-f" + factura.getCodPeriodo());

        if (factura.getCodCliente() != null) {
            list.add("-c" + factura.getCodCliente());
        } else {

            if (factura.getCodClienteDesde() != null //
                    && factura.getCodClienteHasta() != null //
                    && factura.getCodClienteDesde().equals(factura.getCodClienteHasta())) {

                list.add("-c" + factura.getCodClienteDesde());
            } else {
                if (factura.getCodClienteDesde() != null) {
                    list.add("-d" + factura.getCodClienteDesde());
                }

                if (factura.getCodClienteHasta() != null) {
                    list.add("-h" + factura.getCodClienteHasta());
                }
            }
        }

        if (factura.getIndFormapago() != null) {
            list.add("-o" + factura.getIndFormapago());
        }

        if (simulacion) {
            list.add("-s1");
        }

        if (factura.getFecEmision() != null) {
            // YYYYMMDD
            list.add("-e " + (new SimpleDateFormat("yyyyMMdd")).format(factura.getFecEmision()));
        }

        if (factura.getNumSerieBIDTO() != null && factura.getNumSerieBIDTO().getId() != null) {
            list.add("-r" + factura.getNumSerieBIDTO().getId());
        }

        if (factura.getCodClienteFacturaGsParam() != null) {
            list.add("-w" + factura.getCodClienteFacturaGsParam());
        }

        return list;
    }

    private void logFacturacion(String nomUsuarora, boolean simulacion, String params) throws BusinessException, RuleException, ApiException {
        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(null);
        logcc.setCodAbonado(null);
        logcc.setTxtUsuario(nomUsuarora);
        if (simulacion) {
            logcc.setTxtOperacion(ILogCCBusiness.OPERACION.FACTURACION_SIMULACION.name());
            logcc.setDescription("FACTURACION_SIMULACION [" + params + "]");
        } else {
            logcc.setTxtOperacion(ILogCCBusiness.OPERACION.FACTURACION.name());
            logcc.setDescription("FACTURACION [" + params + "]");
        }
        logcc.setClass(FacturaBIBusiness.class);
        logCCBusiness.create(logcc);
    }

    private void procesoFacturacionON() {
        synchronized (lockProcesosFacturacionActivos) {
            if (procesosFacturacionActivos == 0)
                procesoFacturacionOn = true;

            procesosFacturacionActivos++;
        }
    }

    private void procesoFacturacionOFF() {
        synchronized (lockProcesosFacturacionActivos) {
            procesosFacturacionActivos--;

            if (procesosFacturacionActivos == 0)
                procesoFacturacionOn = false;
        }
    }

    private void procesoPasoCobrosON() {
        synchronized (lockProcesosPasoCobrosActivos) {
            if (procesosPasoCobrosActivos == 0)
                procesoPasoCobrosOn = true;

            procesosPasoCobrosActivos++;
        }
    }

    private void procesoPasoCobrosOFF() {
        synchronized (lockProcesosPasoCobrosActivos) {
            procesosPasoCobrosActivos--;

            if (procesosPasoCobrosActivos == 0)
                procesoPasoCobrosOn = false;
        }
    }

    private void createMessagePasoACobros(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {
        try {
            TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(factura.getTipDocum());
            boolean create;
            ParamGSDTO param;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREATE_MESSAGE_PASO_A_COBROS_ALL_TIPO_DOCUMENTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                create = true;
            } else {
                // Alfredo comenta que sólo notifiquemos los pasos a cobros de las facturas inmediatas o abonos
                create = tdoc.equals(TipoDocumentoEnum.INSTANTANEA) || tdoc.equals(TipoDocumentoEnum.ABONO);
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePasoACobrosDTO messagePasoACobrosManual = new MessagePasoACobrosDTO();
                messagePasoACobrosManual.setCodEjecucion(0);
                messagePasoACobrosManual.setNumFactInterno(factura.getId());

                messageMQBusiness.create(
                        new MessageMQDTO(mapper.writeValueAsString(messagePasoACobrosManual), new QueueMQDTO(ConstantesMQ.Queues.PASO_A_COBROS)));
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void crearFacturaValidar(FacturaBIDTO factura) throws RuleException {
        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_FACTURA_INMEDIATA))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        if (!gosSecurity.tienePermiso(GosPermisosEnum.FACTURAI_EDITAR_FECHA)
                && UtilsEnum.instance.compararFechas(factura.getFecEmision(), new Date()) != 0)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        if (!gosSecurity.tienePermiso(GosPermisosEnum.FACTURAI_EDITAR_FECHA)
                && UtilsEnum.instance.compararFechas(factura.getFecEmision(), new Date()) != 0)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        if (!gosSecurity.tienePermiso(GosPermisosEnum.FACTURAI_EDITAR_NUMERO) && !StringUtils.isBlank(factura.getNumFactura()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        if (!comprobarEstadoProceso()) {
            arrancarProceso();
        }
    }

    @Override
    public Long pasoProformaInmediata(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException {

        if (factura.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }

        FacturaBIDTO f = findById(new FacturaBIDTO(factura.getId()));

        if (f.getTipDocum().longValue() != TipoDocumentoEnum.PROFORMA.getId()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
        }

        f.setId(null);
        f.setNumFactura(null);
        f.setFecEmision(new Date());
        f.setFecVencimiento(null);
        f.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
        List<FacturaConceptoBIDTO> c = new ArrayList<>();
        if (f.getConceptos() != null) {
            for (FacturaConceptoBIDTO ele : f.getConceptos()) {
                if (ele.getTipConcepto() != null && ele.getTipConcepto().intValue() != 1) {
                    c.add(ele);
                }
            }
        }
        f.setConceptos(c);

        ClientesBIDTO cliente = clientesBIBusiness.findById(new ClientesBIDTO(f.getCodCliente()));
        Long numf = crearFactura(cliente, f, f.getConceptos(), ILogCCBusiness.OPERACION.CREAR_FACTURA_BASE_PROFORMA).getResult().getId();
        if (numf != null) {
            f = new FacturaBIDTO(factura.getId());
            f.setTipDocum(TipoDocumentoEnum.PROFORMA.getId());
            delete(f);
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_PASAR_FI));
        }
        return numf;
    }

    @Override
    public void pararProceso() throws RuleException {
        try {
            sshBusiness.pararProcesoFactuacion();
        } catch (BusinessException e) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ESTADO_ERROR));
        }
    }

    @Override
    public void pagar(FacturaBIDTO dto) throws BusinessException, RuleException {
        pagar(dto, CodigoProcesoPagoEnum.PAGO_MANUAL, StringUtils.EMPTY);
    }

    @Override
    public void pagar(FacturaBIDTO dto, CodigoProcesoPagoEnum modoPago, String descripcion) throws BusinessException, RuleException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }
        if (modoPago == null || modoPago.equals(CodigoProcesoPagoEnum.NO_ESPECIFICADO))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        try {
            // pasamos a cobros
            FacturaBIDTO fd = findHeader(new FacturaBIDTO(dto.getId()));
            if (fd.getIndPacobros() == null || fd.getIndPacobros().intValue() < 1)
                pasoACobros(new FacturaBIDTO(dto.getId()));

            List<CarteraCODTO> list = carteraCOBusiness.find(new CarteraCODTO(fd));
            if (list != null && !list.isEmpty()) {
                CollectionsCODTO cpay = null;
                // pagamos la factura.
                for (CarteraCODTO c : list) {
                    cpay = new CollectionsCODTO();
                    cpay.setCodIntroCartera(c.getId());
                    cpay.setCodCliente(fd.getCodCliente());
                    cpay.setCodFormaPago(fd.getIndFormapago());
                    cpay.setTxtFormaPago(fd.getTxtNumformatopago());
                    cpay.setNumfactinterno(fd.getId());
                    cpay.setNumFact(fd.getNumFactura());
                    cpay.setCodtipdocum(fd.getTipDocum() != null ? fd.getTipDocum().intValue() : null);
                    if (c.getImpDebe() != null && c.getImpDebe().doubleValue() > 0) {
                        cpay.setImporte(Math.abs(c.getImpDebe()));
                    } else {
                        cpay.setImporte(Math.abs(c.getImpHaber()) * -1);
                    }
                    cpay.setFecCargo(new Date());
                    cpay.setFecIntro(new Date());
                    cpay.setRealizaPago(3);
                    cpay.setCodProceso(modoPago != null ? modoPago.getValue() : CodigoProcesoPagoEnum.PAGO_MANUAL.getValue()); // 3
                    cpay.setTxtObservaciones(descripcion);
                    cpay.setCheckBloqueaoCliente(Boolean.FALSE);
                    collectionCOBusiness.vfnPagos(cpay);
                }
            }

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void deshacerPasoACobro(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        deshacerPasoACobro(dto, true);
    }

    @Override
    public void deshacerPasoACobro(FacturaBIDTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException, ApiException {

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT);
        }

        FacturaBIDTO factura = this.findHeader(dto);
        if (factura.getIndPacobros() != null && factura.getIndPacobros() > 0) {

            Long total = carteraCOBusiness.existeEnCarteraPorNumFactInterno(new CarteraCODTO(factura));
            if (total == null || total.intValue() == 0) {
                CollectionsCODTO c = new CollectionsCODTO();
                c.setNumfactinterno(factura.getId());
                c.setCheckBloqueaoCliente(validarBloqueoCliente);
                collectionCOBusiness.desaplicarFactura(c);
            }
            introCarteraCOBusiness.delete(new IntroCarteraCODTO(factura.getId()));
            carteraCOBusiness.delete(new CarteraCODTO(factura));
            canceladoCOBusiness.delete(new CanceladoCODTO().setNumFacInternoObject(factura.getId()));

            factura.setIndPacobros(Constantes.Facturas.FUERA_COBROS);
            this.actualizarPasoACobros(factura);
        }

    }

    @Override
    public byte[] imprime(FacturaBIDTO factura, int origenPeticion) throws BusinessException, RuleException {

        byte[] facturaPDF = null;

        StringBuilder urlFile = new StringBuilder();

        if (!validarDescargaFactura(factura)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        if (param != null) {
            urlFile.append(param.getValor());
            if (StringUtils.isBlank(urlFile)) {
                urlFile = new StringBuilder("/gossresources/FacadeServlet?GetConn=jdbc.1");
            }
        }

        urlFile.append("&origenPeticion=").append(origenPeticion).append("&GetBill=").append(factura.getId());

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FACTURA_IMPR_PERSONALIZADA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            urlFile.append(param.getValor());
        }

        if (!StringUtils.isBlank(urlFile)) {
            try {
                facturaPDF = IOUtils.toByteArray(new URL(urlFile.toString()).openStream());
            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
            }
        }

        return facturaPDF;
    }

    @Override
    public byte[] imprimeElectronica(FacturaBIDTO factura) throws BusinessException, RuleException {

        byte[] facturaElectronica = null;

        StringBuilder urlFile = new StringBuilder();

        if (factura.getIndPacobros() == 0) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_NO));
        }

        if (!validarDescargaFactura(factura)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        // find by id factura y comprobar indPacobros si 0 throw rule exception

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        if (param != null) {
            urlFile.append(param.getValor());
            if (StringUtils.isBlank(urlFile)) {
                urlFile = new StringBuilder("/gossresources/FacadeServlet?GetConn=jdbc.1");
            }
        }

        urlFile.append("&GetEFactura=").append(factura.getId());

        if (!StringUtils.isBlank(urlFile)) {
            try {
                facturaElectronica = IOUtils.toByteArray(new URL(urlFile.toString()).openStream());
            } catch (Exception ex) {
                logger.debug(ex.getMessage(), ex);
            }
        }

        return facturaElectronica;
    }

    @Override
    protected void afterFindById(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null && bonoSocialBIBusiness.isActive())
            aplicarBonoSocialAFactura(bonoSocialBIBusiness.getBonoSocial(dto.getCodCliente()), dto, true);
    }

    @Override
    protected void afterFind(List<FacturaBIDTO> list, FacturaBIDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        if (bonoSocialBIBusiness.isActive() && list != null) {
            for (FacturaBIDTO facturaLoop : list) {
                aplicarBonoSocialAFactura(bonoSocialBIBusiness.getBonoSocial(facturaLoop.getCodCliente()), facturaLoop, true);
            }
        }
    }

    @Override
    protected void afterFindAll(List<FacturaBIDTO> list) throws RuleException, BusinessException {
        super.afterFindAll(list);

        if (bonoSocialBIBusiness.isActive() && list != null) {
            for (FacturaBIDTO facturaLoop : list) {
                aplicarBonoSocialAFactura(bonoSocialBIBusiness.getBonoSocial(facturaLoop.getCodCliente()), facturaLoop, true);
            }
        }
    }

    @Override
    public void actualizarVerifactuRemisionEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0001);

        if (dto.getVerifactuRemisionEstado() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "verifactuRemisionEstado");

        try {
            getDao().actualizarVerifactuRemisionEstado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarVerifactuRegistroEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0001);

        if (dto.getVerifactuRegistroEstado() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "verifactuRegistroEstado");

        try {
            getDao().actualizarVerifactuRegistroEstado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarVerifactuRequerimientoEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0001);

        if (dto.getVerifactuRequerimientoEstado() == null)
            throw new ApiException(ClassIdEnum.CLASS_0014, GenericErrorEnum.ERROR_0002, "verifactuRequerimientoEstado");

        try {
            getDao().actualizarVerifactuRequerimientoEstado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Aplica las propiedades necesarios para tratar la factura por VeriFactu.
     */
    private void pasarFacturaACobrosVeriFactu(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(dto, "dto");
        Objects.requireNonNull(dto.getFecEmision(), "dto.fecEmision");
        Objects.requireNonNull(dto.getNumSerieBIDTO(), "dto.numSerieBIDTO");

        // Obtenemos el modo de trabajo para la fecha de emisión
        ModoTrabajoVFEnum modoTrabajo = modosTrabajoVFBusiness.modoTrabajoParaFecha(dto.getFecEmision());

        // Si no existe ningún modo de trabajo el sistema no está trabajando con VeriFactu en la fecha de emisión de la factura.
        if (modoTrabajo == null)
            return;

        // Si la serie de la factura está bloquedada detenemos el proceso.
        excepcionesVFBusiness.serieBloqueada(dto.getNumSerieBIDTO(), true);

        switch (modoTrabajo) {
            case NO_VERIFACTU:
                dto.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR);
                actualizarVerifactuRegistroEstado(dto);
                break;
            case VERIFACTU:
                dto.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                actualizarVerifactuRemisionEstado(dto);
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, modoTrabajo, ModoTrabajoVFEnum.class));
        }
    }

    public static void setProcesoFacturacionOn(boolean procesoFacturacionOn) {
        FacturaBIBusiness.procesoFacturacionOn = procesoFacturacionOn;
    }

    public static void setProcesoPasoCobrosOn(boolean procesoPasoCobrosOn) {
        FacturaBIBusiness.procesoPasoCobrosOn = procesoPasoCobrosOn;
    }

    public static void setLockProcesosFacturacionActivos(Object lockProcesosFacturacionActivos) {
        FacturaBIBusiness.lockProcesosFacturacionActivos = lockProcesosFacturacionActivos;
    }

    public static void setProcesosFacturacionActivos(Integer procesosFacturacionActivos) {
        FacturaBIBusiness.procesosFacturacionActivos = procesosFacturacionActivos;
    }

    public static void setLockProcesosPasoCobrosActivos(Object lockProcesosPasoCobrosActivos) {
        FacturaBIBusiness.lockProcesosPasoCobrosActivos = lockProcesosPasoCobrosActivos;
    }

    public static void setProcesosPasoCobrosActivos(Integer procesosPasoCobrosActivos) {
        FacturaBIBusiness.procesosPasoCobrosActivos = procesosPasoCobrosActivos;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setFacturaAbonadoBIBusiness(IFacturaAbonadoBIBusiness facturaAbonadoBIBusiness) {
        this.facturaAbonadoBIBusiness = facturaAbonadoBIBusiness;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    public void setImpuestoBIBusiness(IImpuestoBIBusiness impuestoBIBusiness) {
        this.impuestoBIBusiness = impuestoBIBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setDatosGeneralesCOBusiness(IDatosGeneralesCOBusiness datosGeneralesCOBusiness) {
        this.datosGeneralesCOBusiness = datosGeneralesCOBusiness;
    }

    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setProcessBusiness(IProcessBusiness processBusiness) {
        this.processBusiness = processBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setBonoSocialBIBusiness(IBonoSocialBIBusiness bonoSocialBIBusiness) {
        this.bonoSocialBIBusiness = bonoSocialBIBusiness;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    public void setModosTrabajoVFBusiness(IModosTrabajoVFBusiness modosTrabajoVFBusiness) {
        this.modosTrabajoVFBusiness = modosTrabajoVFBusiness;
    }

    public void setExcepcionesVFBusiness(IExcepcionesVFBusiness excepcionesVFBusiness) {
        this.excepcionesVFBusiness = excepcionesVFBusiness;
    }
}
