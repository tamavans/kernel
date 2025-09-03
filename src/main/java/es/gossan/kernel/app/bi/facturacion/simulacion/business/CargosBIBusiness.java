package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.PeriodosFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.CargosBIMapper;
import es.gossan.kernel.app.cc.almacen.business.IIVOrdenesCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CargosBIBusiness extends AdapterBasicBusiness<CargosBIDTO, CargosBIMapper> implements ICargosBIBusiness {

    private static final long serialVersionUID = -5611199036653450248L;

    private transient IContextApp contextApp;
    private ILogCCBusiness logCCBusiness;
    private IIVOrdenesCCBusiness ivOrdenesCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IMessageMQBusiness messageMQBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CargosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        inicializar(dto);

        validateCargo(dto);

        ClientesBIDTO cliente = new ClientesBIDTO(dto.getCodCliente());
        cliente.setCodPeriodo(dto.getPeriodo().getId());
        List<ClientesBIDTO> bcList = clientesBIBusiness.find(cliente);

        if (bcList != null && !bcList.isEmpty()) {
            cliente = bcList.get(0);
            if (cliente.getIndFacturado() != null && cliente.getIndFacturado().intValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_PERIODO_FACTURADO,
                        dto.getConcepto().getName(), new PeriodosFormatter().asString(dto.getPeriodo())));
            }
        } else {
            // duplicara para este periodo si no existe siempre que la fecha sea anterior a la fecha actual
            cliente = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCodCliente()));
            if (cliente != null) {
                List<PeriodosBIDTO> listPeriodos = periodosBIBusiness
                        .find(PeriodosBIDTO.builder().id(dto.getPeriodo().getId()).codCiclo(cliente.getCiclo().getId()).build());
                if (listPeriodos != null && !listPeriodos.isEmpty()) {
                    PeriodosBIDTO periodo = listPeriodos.get(0);
                    if (UtilsEnum.instance.compararFechas(periodo.getFecDesde(), new Date()) <= 0) {
                        cliente = ClientesBIDTO.builder().id(dto.getCodCliente()).codPeriodo(dto.getPeriodo().getId()).build();
                        cliente.setCiclo(new CiclosBIDTO(periodo.getCodCiclo()));
                        cliente.setFecDesde(periodo.getFecDesde());
                        cliente.setFecHasta(periodo.getFecHasta());
                        cliente.setCodPeriodo(periodo.getId());
                        clientesBIBusiness.duplicarCliente(cliente);
                    }
                }
            }
        }
    }

    @Override
    protected void afterCreate(CargosBIDTO dto, CargosBIDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        item.setClass(CargosBIBusiness.class);
        item.setDescription(" c:" + dto.getCodCliente() + " nej:" + dto.getId());
        logCCBusiness.create(item);

        if (dto.getConcepto() != null && StringUtils.isBlank(dto.getTxtConcepto())) {
            dto.setTxtConcepto(dto.getConcepto().getName());
        }

        if (dto.getCodArticulo() != null && dto.getCodAlmacen() != null) {
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO(null,
                    "Generada Automáticamente ~ CE " + new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME).format(new Date()));
            orden.setCodOrigen(dto.getCodAlmacen());
            orden.setCodDestino(dto.getCodCliente());
            orden.setIndOrden(TipoOrdenesEnum.ALMACEN_CLIENTE.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            orden.setFecFin(new Date());
            orden.setFecOrden(new Date());
            orden.setArticulos(new ArrayList<>());

            IVOrdenListaCCDTO linea = new IVOrdenListaCCDTO();
            orden.getArticulos().add(linea);

            linea.setArticulo(new IVArticulosCCDTO(dto.getCodArticulo(), null));
            linea.getArticulo().setNumAtributos(0l);
            linea.setCerrado(true);
            linea.setCodSeq(1l);
            linea.setFacturado(true);
            linea.setEstado(orden.getEstado());
            linea.setFecCierre(new Date());
            linea.setFecFin(new Date());
            linea.setImpCoste(dto.getImpCargo());
            linea.setNumUnidades(dto.getNumUnidades());
            linea.setOrden(orden);

            ivOrdenesCCBusiness.create(orden);
        }

        createMessage(dto, ConstantesMQ.Queues.CREAR_CARGO_EXTRA);
    }

    @Override
    protected void beforeModify(CargosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        inicializar(dto);

        validateCargo(dto);
    }

    @Override
    protected void afterModify(CargosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        item.setClass(CargosBIBusiness.class);
        item.setDescription(String.format(" c: %d nej: %d", dto.getCodCliente(), dto.getId()));
        logCCBusiness.create(item);

        if (dto.getConcepto() != null && StringUtils.isBlank(dto.getTxtConcepto())) {
            dto.setTxtConcepto(dto.getConcepto().getName());
        }

        createMessage(dto, ConstantesMQ.Queues.EDITAR_CARGO_EXTRA);
    }

    @Override
    protected void afterDelete(CargosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        item.setClass(CargosBIBusiness.class);
        item.setDescription(String.format(" c: %d nej: %d", dto.getCodCliente(), dto.getId()));
        logCCBusiness.create(item);

        if (dto.getCodArticulo() != null && dto.getCodAlmacen() != null) {
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO(null,
                    "Generada Automáticamente ~ CE " + new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME).format(new Date()));
            orden.setCodDestino(dto.getCodAlmacen());
            orden.setCodOrigen(dto.getCodCliente());
            orden.setIndOrden(TipoOrdenesEnum.CLIENTE_ALMACEN.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            orden.setFecFin(new Date());
            orden.setFecOrden(new Date());
            orden.setArticulos(new ArrayList<>());

            IVOrdenListaCCDTO linea = new IVOrdenListaCCDTO();
            orden.getArticulos().add(linea);

            linea.setArticulo(new IVArticulosCCDTO(dto.getCodArticulo(), null));
            linea.getArticulo().setNumAtributos(0l);
            linea.setCerrado(true);
            linea.setCodSeq(1l);
            linea.setFacturado(true);
            linea.setEstado(orden.getEstado());
            linea.setFecCierre(new Date());
            linea.setFecFin(new Date());
            linea.setImpCoste(dto.getImpCargo());
            linea.setNumUnidades(dto.getNumUnidades());
            linea.setOrden(orden);

            ivOrdenesCCBusiness.create(orden);
        }

        createMessage(dto, ConstantesMQ.Queues.ELIMINAR_CARGO_EXTRA);
    }

    @Override
    public void rehabilitarAbonadoCargos(CargosBIDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getCodAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_ABONADOS_NAME_SINGULAR);

        try {
            getDao().rehabilitarAbonadoCargos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void cambiarAbonadoCliente(CargosBIDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_NAME_SINGULAR);

        if (dto.getCodAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_ABONADOS_NAME_SINGULAR);

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void createAll(List<CargosBIDTO> newCargos) throws BusinessException, RuleException, ApiException {
        if (newCargos != null && !newCargos.isEmpty()) {
            for (CargosBIDTO cargo : newCargos) {
                inicializar(cargo);
                validateCargo(cargo);
                try {
                    doCreate(cargo);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }
        }
        log4CreateAll(newCargos);
    }

    private void validateCargo(CargosBIDTO dto) throws ApiException, BusinessException, RuleException {
        if (dto.getFecCargos() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CARGOS_FIELD_FECCARGOS);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_NAME_SINGULAR);

        if (dto.getConcepto() == null || dto.getConcepto().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CONCEPTOS_NAME_SINGULAR);

        if (dto.getPeriodo() == null || dto.getPeriodo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_PERIODOS_NAME_SINGULAR);

        if (dto.getImpCargo() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CARGOS_FIELD_IMPCARGO);

        if (dto.getImpCargo() < 0)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CARGOS_FIELD_IMPCARGO);

        if (dto.getNumUnidades() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CARGOS_FIELD_NUMUNIDADES);

        if (dto.getNumUnidades() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_CARGOS_FIELD_NUMUNIDADES);

        ClientesBIDTO clienteBI = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCodCliente()));
        if (clienteBI == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_NAME_SINGULAR);

        List<PeriodosBIDTO> periodosDisponibles = periodosDisponibles(clienteBI, false);

        if (periodosDisponibles.stream().filter(periodo -> periodo.getId().equals(dto.getPeriodo().getId())).count() == 0)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_PERIODOS_NAME_SINGULAR);
    }

    private void inicializar(CargosBIDTO dto) {
        GosUserDTO user = contextApp.getUser();

        if (user != null)
            dto.setNomUsuarora(user.getUsername());

        if (dto.getNumFactinterno() == null)
            dto.setNumFactinterno(0l);

        if (dto.getConcepto() != null && StringUtils.equalsIgnoreCase(dto.getConcepto().getName(), dto.getTxtConcepto()))
            dto.setTxtConcepto(null);

        // el facturador necesita que sea un menos -1.
        if (dto.getCodAbonado() == null || dto.getCodAbonado() == 0)
            dto.setCodAbonado(-1l);

        if (dto.getNumCargo() == null)
            dto.setNumCargo(1l);

        if (dto.getIndDebe() == null)
            dto.setIndDebe(1);

        if (dto.getCodModulo() == null)
            dto.setCodModulo(1l);

        if (dto.getNumUnidades() == null)
            dto.setNumUnidades(1d);

        if (dto.getIndFacturable() == null)
            dto.setIndFacturable(1);

        if (dto.getFecCargos() == null)
            dto.setFecCargos(new Date());
    }

    private void log4CreateAll(List<CargosBIDTO> listado) throws RuleException, BusinessException, ApiException {
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(null);
        item.setCodCliente(null);
        item.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR_TODOS.name());
        item.setClass(CargosBIBusiness.class);
        item.setDescription(String.format(" Create All BI Cargos, total : %d", listado != null ? listado.size() : 0));
        logCCBusiness.create(item);
    }

    private void createMessage(CargosBIDTO dto, Long queue) throws BusinessException, RuleException, ApiException {
        try {
            messageMQBusiness.create(new MessageMQDTO(getBodyMessage(dto), new QueueMQDTO(queue)));
        } catch (JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private String getBodyMessage(CargosBIDTO dto) throws JsonProcessingException {
        // Se decice meter el DTO completo ya que en los mensajes para el borrado son necesarios, ya que cuando MQ vaya a tratar el mensaje no
        // existirá
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Include.NON_NULL);
        return mapper.writeValueAsString(dto);
    }

    /**
     * @param cliente
     *            Cliente para el que queremos obtener los periodos no facturados para crear un cargo extra.
     * @param paraMostrar
     *            Limita los periodos a aquellos que están habilitados para mostrarse y comple con la restricción de la fecha límite.
     * @return Listado de periodos a los que se puede asociar un cargo extra de un cliente.
     * @throws ApiException
     *             Si clientes es {@code null}.
     * @throws ApiException
     *             Si cliente.id es {@code null}.
     * @throws ApiException
     *             Si cliente.ciclo.id es {@code null}.
     */
    @Override
    public List<PeriodosBIDTO> periodosDisponibles(ClientesBIDTO cliente, boolean paraMostrar) throws BusinessException, RuleException, ApiException {
        if (cliente == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (cliente.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "cliente.id");

        if (cliente.getCiclo() == null && cliente.getCiclo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_CARGOS_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "cliente.ciclo.id");

        List<PeriodosBIDTO> periodos = new ArrayList<>();

        PeriodosBIDTO filtroPeriodos = new PeriodosBIDTO();

        filtroPeriodos.setCodCiclo(cliente.getCiclo().getId());
        filtroPeriodos.setIndFacturado(0);

        if (paraMostrar) {
            filtroPeriodos.setIndMostrar(1);
            filtroPeriodos.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
        }

        List<PeriodosBIDTO> periodosActivos = periodosBIBusiness.find(filtroPeriodos);

        filtroPeriodos = new PeriodosBIDTO();
        filtroPeriodos.setCodCliente(cliente.getId());

        PeriodosBIDTO siguientePeriodoCliente = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodos);

        if (siguientePeriodoCliente == null)
            siguientePeriodoCliente = periodosBIBusiness.obtenerSiguientePeriodoCliente(filtroPeriodos);

        if (periodosActivos != null && !periodosActivos.isEmpty() && siguientePeriodoCliente != null) {

            for (PeriodosBIDTO periodosActivoLoop : periodosActivos) {

                if (periodosActivoLoop.getReverseId() >= siguientePeriodoCliente.getReverseId()) {
                    periodos.add(periodosActivoLoop);
                }
            }
        }

        return periodos;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setIvOrdenesCCBusiness(IIVOrdenesCCBusiness ivOrdenesCCBusiness) {
        this.ivOrdenesCCBusiness = ivOrdenesCCBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }
}
