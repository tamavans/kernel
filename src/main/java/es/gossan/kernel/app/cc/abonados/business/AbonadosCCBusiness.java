package es.gossan.kernel.app.cc.abonados.business;

import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriteriaDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ModoFacturaEnum;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoCCUtils;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoGolixCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoGolixVoipCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsOperacionEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadoPaqueteRelacionados;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.dto.app.cc.abonados.CosteTotalPaqueteContratadoConsultaEnum;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoGenerarCargoEnum;
import es.gossan.common.dto.app.cc.almacen.EstadosPuertosCTOEnum;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoIndTipoDescuentoEnum;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoMKDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaCableMovilRADTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessageAbonadoDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.DismissLineService;
import es.gossan.kernel.app.bi.facturacion.business.IAbonadosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IAbonadosServicioBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IndicadorActuacion;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.ICargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.kernel.app.cc.almacen.business.IIVCTOAbonadoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.ge.data.business.IOperacionesLogGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.kernel.app.it.avatel.atenea.ICreateAteneaFactory;
import es.gossan.kernel.app.mk.business.IAgrupacionesMKBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.app.pr.IProvisionStatus;
import es.gossan.kernel.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.ra.llamadas.business.ILlamadaCableMovilRABusiness;
import es.gossan.kernel.app.ra.tarificacion.business.IAnomaliaRABusiness;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.ContextoAsignarValores;
import es.gossan.kernel.app.st.personalizacion.validaciones.ContextoValidacion;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.instalacion.acciones.ContextoAccion;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.lucene.business.ILuceneClientBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;
import jakarta.annotation.PostConstruct;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosCCBusiness extends AdapterBasicBusiness<AbonadosCCDTO, AbonadosCCMapper> implements IAbonadosCCBusiness {

    private static final long LIMIT_SUBSCRIBER = 200l;

    private static final long serialVersionUID = -376630386427787719L;
    private static final Logger logger = LoggerFactory.getLogger(AbonadosCCBusiness.class);

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El paquete asignado al abonado no tiene servicios, por tanto, no se puede asignar servicios opcionales al abonado
         */
        ERROR_1001("1001", "El paquete asignado al abonado no tiene servicios, no se puede asignar servicios opcionales al abonado"), //
        /**
         * Description: El servicio {0} no es un servicio opcional en el paquete asgiando al abonado
         */
        ERROR_1002("1002", "El servicio {0} no es un servicio opcional en el paquete asgiando al abonado"), //
        /**
         * Description: El servicio opcional {0}, que desea modificar, no existe en la base de datos
         */
        ERROR_1003("1003", "El servicio opcional {0}, que desea modificar, no existe en la base de datos"), //
        /**
         * Description: No se puede desinstalar un abonado si está en baja
         */
        ERROR_1004("1004", "No se puede desinstalar un abonado si está en baja"), //
        /**
         * Description: No se puede instalar un abonado si está en baja
         */
        ERROR_1005("1005", "No se puede instalar un abonado si está en baja"), //
        /**
         * Description: Solape de fecha para el servicio: {0}
         */
        ERROR_1006("1006", "Solape de fecha para el servicio: {0}")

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

    }

    private static final FSync<String, AbonadosCCDTO, AbonadosCCDTO> createSync = new FSync<>();
    private static final FSync<Long, AbonadosCCDTO, AbonadosCCDTO> modifySync = new FSync<>();

    private static final String ID = "id";
    private static final String FEC_BAJA = "fecBaja";
    private static final String TXT_TERMINAL = "txtTerminal";
    private static final String CLIENTE_ID = "cliente.id";
    private static final String ABONADO_OBS = "abonadoObs";
    private static final String ABONADO_OBS_FEC_OPERACION = "abonadoObs.fecOperacion";
    private static final String ABONADO_OBS_MOTIVO = "abonadoObs.motivo";
    private static final String ABONADO_OBS_MOTIVO_ID = "abonadoObs.motivo.id";
    private static final String COD_PASS_TOKEN = "codPassToken";

    private transient GosSecurity gosSecurity;
    private transient IContextApp contextApp;
    private IDireccionCCBusiness direccionCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;
    private transient ILuceneClientBusiness luceneClientBusiness;
    private IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;
    private ILlamadaCableMovilRABusiness llamadaCableMovilRABusiness;
    private IAnomaliaRABusiness anomaliaRABusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IAbonadosBIBusiness abonadosBIBusiness;
    private IAbonadoObsCCBusiness abonadoObsCCBusiness;
    private ILogCCBusiness logCCBusiness;
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    private IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness;
    private IMessageMQBusiness messageMQBusiness;
    private IAbonadoGolixCCBusiness abonadoGolixCCBusiness;
    private IAbonadoGolixVoipCCBusiness abonadoGolixVoipCCBusiness;
    private ICreateAteneaFactory createAteneaFactory;
    private transient IProvisionStatus provisionStatus;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    private transient ContextoAsignarValores contextoAsignarValores;
    private transient ContextoValidacion contextoValidacion;
    private transient ContextoAccion contextoAccion;

    @PostConstruct
    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityCreate(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ABONADO) && !gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ABONADO_SIN_INSTALAR)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ABONADO_SIN_INSTALAR) && dto.getFecInstalacion() != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_INSTALAR));
        }
    }

    @Override
    protected void securityModify(AbonadosCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ABONADO) && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_SIN_INSTALAR)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto.getFecBaja() != null && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_BAJA_ABONADO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_SIN_INSTALAR) && dto.getFecInstalacion() != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    private void validar(AbonadosCCDTO dto, AbonadosCCDTO original) throws RuleException, BusinessException, ApiException {

        if (dto.getId() != null && !existe(dto)) {
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);
        }

        if (StringUtils.isBlank(dto.getTxtTerminal())) {
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, TXT_TERMINAL);
        }

        dto.setTxtTerminal(StringUtils.trim(dto.getTxtTerminal()));

        if (existeTxtTerminal(dto)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_TXT_TERMINAL));
        }

        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABONADO_COMERCIAL_OBLIGATORIO) != null
                && (dto.getCodComercial() == null || dto.getCodComercial() <= 0)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_COMERCIAL));
        }

        if (dto.getServicios() != null && !dto.getServicios().isEmpty() && (dto.getPaquete() == null || dto.getPaquete().getId() == null)) {
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "paquete.id");
        }

        // Es una modificación
        if (original != null) {
            if (original.getFecInstalacion() == null && dto.getFecInstalacion() != null && original.getFecBaja() != null) {
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1005);
            }

            if (original.getCodPassToken() != null) {
                if (dto.getCodPassToken() == null)
                    throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_PASS_TOKEN);

                if (!original.getCodPassToken().equals(dto.getCodPassToken()))
                    throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD);
            }
        }

        validarAbonadoServicio(dto);
    }

    @Override
    protected void beforeCreate(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        setUpForNew(dto);

        contextoAsignarValores.obtenerAsignadorValoresAbonado().asignarValores(dto);

        validar(dto, null);

        contextoValidacion.obtenerValidadorAbonado().validar(dto);

        if (dto.getIndCtafacturable() == null) {
            dto.setIndCtafacturable(1);
        }

        if (dto.getDireccion() != null) {
            if (dto.getDireccion().getId() == null || dto.getDireccion().getId().longValue() == 0) {
                direccionCCBusiness.create(dto.getDireccion());
            } else {
                boolean esDireccionInstalacion = false;
                List<DireccionClienteCCDTO> listInstalacion = direccionClienteCCBusiness.find(new DireccionClienteCCDTO(dto.getCliente(),
                        DireccionCCDTO.builder().tipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValue())).build()));
                if (listInstalacion != null && !listInstalacion.isEmpty()) {
                    for (DireccionClienteCCDTO dc : listInstalacion) {
                        if (dc.getDireccion().getId().equals(dto.getDireccion().getId())) {
                            esDireccionInstalacion = true;
                            break;
                        }
                    }
                }

                if (!esDireccionInstalacion)
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_DIRECCION_INSTALACION));

                direccionCCBusiness.modify(dto.getDireccion());
            }
        } else {
            ClienteCCDTO filtro = new ClienteCCDTO(dto.getCliente().getId());
            filtro.setTipoDireccion(TipoDireccionEnum.INSTALACION.getValue().intValue());
            DireccionCCDTO direccionInstalacion = direccionCCBusiness.obtenerDireccionCliente(filtro);
            dto.setDireccion(direccionInstalacion);
        }

        if (dto.getId() == null || dto.getId().longValue() <= 0) {
            try {
                logger.info("Obteniendo id...");
                dto.setId(getDao().nextId());
                logger.info("############# id: {} ###################", dto.getId());
                dto.setCodSec(1l);

                dto.setFecAlta(new Date());
                dto.setFecDesde(new Date());

            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        }

        if (dto.getCiclo() == null || dto.getCiclo().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ciclo.id"));
        }

        if (dto.getIndSnmp() == null) {
            dto.setIndSnmp(0);
        }

        if (dto.getCodPrepago() == null) {
            dto.setCodPrepago(0);
        }

        if (!StringUtils.isBlank(dto.getTxtTerminal())) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SALTAR_VALIDACION_LLAMADAS_TERMINAL);
            if ((param == null || StringUtils.isBlank(param.getValor())) && dto.getFecInstalacion() != null) {
                validarRALLamadas(dto);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "TxtTerminal es obligatorio");
        }

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null && dto.getPaquete().getBoolTelefonia()
                && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_PAQUETE_TELEF_SIN_PTARIF));
        }

        dto.setFecAlta(new Date());
        // si se instala igualamos la fecha desde
        if (dto.getFecInstalacion() != null) {
            dto.setFecDesde(dto.getFecInstalacion());
        } else {
            if (dto.getFecDesde() == null) {
                dto.setFecDesde(new Date());
            }
        }

        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        dto.setFecInstalacion(UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion()));

        dto.setCodPassTokenSave(System.currentTimeMillis());

        abonadoGolixCCBusiness.abonadosCCBusinessBeforeCreate(dto);
        abonadoGolixVoipCCBusiness.abonadosCCBusinessBeforeCreate(dto);
    }

    private void validarRALLamadas(AbonadosCCDTO dto) throws BusinessException, RuleException {
        Date fechaLimite = null;
        fechaLimite = fechaMenorRALLamadas(dto);
        // comparamos que la fecha de instalacion no sea inferior a la fecha indicada.
        if (fechaLimite != null && UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion()).after(UtilsEnum.instance.limpiarFecha(fechaLimite))) {
            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_FEC_INS, sdf.format(fechaLimite)));
        }
    }

    @Override
    public Date fechaMenorRALLamadas(AbonadosCCDTO dto) throws BusinessException {
        Date fechaLimiteAn = null;
        Date fechaLimite = null;
        AnomaliaRADTO afiltro = new AnomaliaRADTO();
        LlamadaCableMovilRADTO llfiltro = new LlamadaCableMovilRADTO();

        llfiltro.setNumLlamante(dto.getTxtTerminal());
        afiltro.setNumMovil1(dto.getTxtTerminal());

        fechaLimiteAn = anomaliaRABusiness.findIniLlamada(afiltro);
        fechaLimite = llamadaCableMovilRABusiness.findIniLlamada(llfiltro);
        if (fechaLimite != null && fechaLimiteAn != null
                && UtilsEnum.instance.limpiarFecha(fechaLimite).after(UtilsEnum.instance.limpiarFecha(fechaLimiteAn))) {
            fechaLimite = fechaLimiteAn; // Nos quedamos con la menor
        } else {
            if (fechaLimite == null) {
                fechaLimite = fechaLimiteAn;
            }
        }

        return fechaLimite;
    }

    @Override
    protected void afterCreate(AbonadosCCDTO dto, AbonadosCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        atributosPersistir(dto);

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (AbonadoServicioCCDTO item : dto.getServicios()) {
                item.setAbonado(dto);
                abonadoServicioCCBusiness.create(item);
            }
        }

        // Creamos los artículos asociados al abonado
        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            for (AbonadoArticuloCCDTO abonadoArticuloLoop : dto.getArticulos()) {

                abonadoArticuloLoop.setAbonado(created);

                abonadoArticuloCCBusiness.create(abonadoArticuloLoop);
            }
        }

        /*
         * en abonadosDescTarifCCBusiness guardaremos el codsec de bi pero al crear tenemos dos posibilidades,
         * 
         * - q se instale -> codsec = 1 (no hay histórico antes de instalar) - no
         */
        if (!paramDescTarifCompatible() && dto.getDescuentosTarif() != null && !dto.getDescuentosTarif().isEmpty()) {
            for (AbonadosDescTarifCCDTO item : dto.getDescuentosTarif()) {
                item.setAbonado(dto);
                abonadosDescTarifCCBusiness.create(item);
            }
        }
        actualizarConsumosMinimos(dto);

        if (AbonadoCCUtils.debePasarBI(dto)) {
            instalarBIAbonado(dto);
        }

        if (dto.getCto() != null && dto.getCto().getCto().getId() != null) {
            dto.getCto().setAbonado(dto);
            dto.getCto().setEstado(EstadosPuertosCTOEnum.OCUPADO.getValue());
            dto.getCto().setFecIntro(new Date());
            ivCTOAbonadoCCBusiness.modify(dto.getCto());
        }

        if (dto.getPenalizacion() != null && dto.getPenalizacion().getPenalizacion() != null
                && dto.getPenalizacion().getPenalizacion().getId() != null) {
            dto.getPenalizacion().setCodAbonado(dto.getId());
            penalizacionAbonadoCCBusiness.create(dto.getPenalizacion());
        }

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto);
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logCCBusiness.create(logDTO);

        luceneClientBusiness.updateDocument(dto.getCliente());

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_ABONADO);

        contextoAccion.obtenerAccionAlta().realizarAccion(dto);

        createMessage(dto, null, ConstantesMQ.Queues.CREAR_ABONADO);

        if (dto.getFecInstalacion() != null) {
            createMessage(dto, null, ConstantesMQ.Queues.INSTALAR_ABONADO);
        }

        if (dto.getSubscribersChild() != null) {
            for (AbonadosCCDTO child : dto.getSubscribersChild()) {
                child.setCodAbonadoPadre(created.getId());
                this.create(child);
            }
        }
    }

    private AbonadosBIDTO toAbonadoBI(AbonadosCCDTO dto, Integer indActuacion, boolean alta) throws BusinessException {
        AbonadosBIDTO bi = new AbonadosBIDTO(dto.getId());

        if (dto.getAgrupaciones() != null && dto.getAgrupaciones().getId() != null) {
            bi.setCodAgrupaciondescuentos(dto.getAgrupaciones().getId());
        }

        if (dto.getCiclo() != null) {
            bi.setCodCiclo(dto.getCiclo().getId());
        }

        bi.setCodCliente(dto.getCliente().getId());
        if (dto.getIndCtafacturable() != null) {
            bi.setCodCtafacturable(dto.getIndCtafacturable().longValue());
        } else {
            bi.setCodCtafacturable(1l);
        }

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null && dto.getPaquete().getId() > 0) {
            bi.setCodPaqueteservicio(dto.getPaquete().getId());
        }

        if (dto.getPlanTarifario() != null && !StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
            bi.setCodPatrontasable(dto.getPlanTarifario().getCodPlantarif());
        }

        // solo lo asignamos en el modo compatibilidad
        if (paramDescTarifCompatible() //
                && dto.getDescuentosTarif() != null //
                && !dto.getDescuentosTarif().isEmpty() //
                && dto.getDescuentosTarif().get(0) != null) {
            bi.setCodPatrontasableDescuento(dto.getDescuentosTarif().get(0).getDescuento().getId());
        }

        bi.setCodPrepago(dto.getCodPrepago());
        if (alta) {
            bi.setFecDesde(dto.getFecInstalacion());
        } else {
            bi.setFecDesde(dto.getFecDesde());
        }

        bi.setFecHasta(dto.getFecHasta());
        bi.setName(dto.getName());
        bi.setNumMinutoslibres(dto.getNumMinutoslibres());
        bi.setTxtTerminal(dto.getTxtTerminal());
        bi.setIndActuacion(indActuacion);
        bi.setFactura(new FacturaBIDTO(null));

        return bi;
    }

    @Override
    protected void beforeModify(AbonadosCCDTO dto, AbonadosCCDTO original) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, original);

        setUpForUpdate(dto, original);

        contextoAsignarValores.obtenerAsignadorValoresAbonado().asignarValores(dto);

        validar(dto, original);

        contextoValidacion.obtenerValidadorAbonado().validar(dto);

        // Si un abonado está en baja no es posible instalarlo
        if (original.getFecBaja() != null)
            dto.setFecInstalacion(UtilsEnum.instance.limpiarFecha(original.getFecInstalacion()));
        else
            dto.setFecInstalacion(UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion()));

        dto.setFechaOperacion(UtilsEnum.instance.limpiarFecha(dto.getFechaOperacion()));

        dto.setFecBaja(original.getFecBaja());
        dto.setFecAlta(original.getFecAlta());
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(original.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(original.getFecHasta()));
        dto.setCodSec(original.getCodSec());
        dto.setCiclo(original.getCiclo()); // Chema indica que no se permite editar el ciclo de un abonado, para modificarlo tienen que solicitarlo a
                                           // soporte.

        if (original.getFecInstalacion() != null)
            dto.setFecInstalacion(original.getFecInstalacion());

        Date fecDesde = dto.getFecDesde();
        if (dto.getFecInstalacion() != null && UtilsEnum.instance.compararFechas(dto.getFecInstalacion(), dto.getFecDesde()) < 0) {
            fecDesde = dto.getFecInstalacion();
        }

        if (dto.isHistorico()) {
            if (original.getFecBaja() != null) {
                dto.setHistorico(false);
                dto.setFechaOperacion(null);
            } else if (UtilsEnum.instance.compararFechas(fecDesde, dto.getFechaOperacion()) >= 0) {
                SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_FEC_DESDE_OPERACION, sdf.format(dto.getFecDesde())));
            }
        }

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null && dto.getPaquete().getBoolTelefonia()
                && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_PAQUETE_TELEF_SIN_PTARIF));
        }

        if (dto.getIndCtafacturable() == null) {
            dto.setIndCtafacturable(1);
        }

        if (dto.getDireccion() != null) {
            if (dto.getDireccion().getId() == null || dto.getDireccion().getId().longValue() == 0) {
                direccionCCBusiness.create(dto.getDireccion());
            } else {
                // La dirección será actualizada sólo si no es la misma que la del cliente, si es la misma se mantiene.
                direccionCCBusiness.modify(dto.getDireccion());
            }
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_DIRECCION_INSTALACION));
        }

        // se añade por compatiilidad entre el campo y la tabla
        if (dto.getDescuentosTarif() == null || dto.getDescuentosTarif().isEmpty()) {
            dto.setDescuentoTarifario(new PatDescuLlamMKRADTO());
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());

        abonadoGolixCCBusiness.abonadosCCBusinessBeforeModify(dto, original);
        abonadoGolixVoipCCBusiness.abonadosCCBusinessBeforeModify(dto, original);
    }

    @Override
    protected AbonadosCCDTO doModify(AbonadosCCDTO dto, AbonadosCCDTO original) throws BusinessInternalException {

        if (original.getFecBaja() != null && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_BAJA_ABONADO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto.isHistorico() && UtilsEnum.instance.compararFechas(original.getFecDesde(), dto.getFechaOperacion()) > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_FEC_DESDE_OPERACION,
                    new SimpleDateFormat().format(original.getFecDesde())));
        }

        original.setDescuentosTarif(abonadosDescTarifCCBusiness.find(new AbonadosDescTarifCCDTO(new AbonadosCCDTO(original.getId()), null)));
        if (original.getDescuentosTarif() != null && !original.getDescuentosTarif().isEmpty()) {
            for (AbonadosDescTarifCCDTO item : original.getDescuentosTarif()) {
                item.setAbonado(original);
            }
        }

        if (dto.getCodSec().longValue() == 1l && dto.getFecInstalacion() != null) {
            dto.setFecDesde(dto.getFecInstalacion());
        }

        if (dto.isHistorico()) {
            // /completamos el objeto para no tener problemas con el equals

            if (!original.equalsProperties(dto)) {
                // tener en cuenta que si la fecha desde es igual a la fecha de operación no hace con histórico
                if (original.getFecHasta() == null && UtilsEnum.instance.equalsObject(original.getFecDesde(), dto.getFechaOperacion())) {
                    dto.setHistorico(false);
                    dto = super.doModify(dto);
                } else {
                    original.setFecHasta(dto.getFechaOperacion());
                    super.doModify(original);
                    dto.setFecDesde(dto.getFechaOperacion());
                    dto.setCodSec(dto.getCodSec() + 1);
                    dto = super.doCreate(dto);
                }
                dto.setModificado(Boolean.TRUE);
            } else {
                try {
                    getDao().refreshToken(dto);
                } catch (Exception e) {
                    throw new BusinessInternalException(e.getMessage(), e);
                }
            }
        } else {
            if (!original.equalsProperties(dto)) {
                dto = super.doModify(dto);
                dto.setModificado(Boolean.TRUE);
            } else {
                try {
                    getDao().refreshToken(dto);
                } catch (Exception e) {
                    throw new BusinessInternalException(e.getMessage(), e);
                }
            }
        }
        return dto;
    }

    @Override
    protected void afterModify(AbonadosCCDTO dto, AbonadosCCDTO original) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto, original);

        // "instalado" indica si se acaba de instalar el abonado, si ya estaba instalado devuelve false
        boolean instalado = instalarYmodificarBIAbonado(dto);

        if (instalado && dto.getFecInstalacion() != null) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SALTAR_VALIDACION_LLAMADAS_TERMINAL);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                validarRALLamadas(dto);
            }
        }

        if (!paramDescTarifCompatible()) {
            // si se instala lo creamos en modificarBIAbonado pero en los otros casos por aquí (por que el cod_sec es el del abonado y no el de
            if (dto.getFecInstalacion() == null || dto.getPlanTarifario() == null || dto.getPaquete() == null
                    || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()) || dto.getPaquete().getId() == null) {
                // si no está instalado el servicio
                // si no instalado cod_sec = 1
                AbonadosCCDTO abonado = new AbonadosCCDTO();
                abonado.setCodSec(1l);
                abonado.setId(dto.getId());
                abonado.setDescuentosTarif(dto.getDescuentosTarif());
                actualizarDescuentosTarifarios(abonado);
            } else {
                actualizarDescuentosTarifarios(dto);
            }
        }

        if (dto.getServiciosBorrados() != null && !dto.getServiciosBorrados().isEmpty()) {
            for (AbonadoServicioCCDTO item : dto.getServiciosBorrados()) {
                item.setAbonado(dto);
                abonadoServicioCCBusiness.delete(item);
            }
        }

        modificarServiciosCCBI(dto, instalado);

        // Creamos, modificamos o eliminamos los artículos del abonado según proceda
        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            for (AbonadoArticuloCCDTO abonadoArticuloLoop : dto.getArticulos()) {

                abonadoArticuloLoop.setAbonado(dto);

                if (abonadoArticuloLoop.isBaja()) {
                    abonadoArticuloCCBusiness.delete(abonadoArticuloLoop);
                } else if (abonadoArticuloLoop.getId() == null)
                    abonadoArticuloCCBusiness.create(abonadoArticuloLoop);
                else
                    abonadoArticuloCCBusiness.modify(abonadoArticuloLoop);
            }
        }

        actualizarConsumosMinimos(dto);

        atributosPersistir(dto);

        atributosDelete(dto);

        if (dto.getCto() != null) {
            IVCTOAbonadoCCDTO filtro = new IVCTOAbonadoCCDTO();
            filtro.setAbonado(dto);
            List<IVCTOAbonadoCCDTO> elist = ivCTOAbonadoCCBusiness.find(filtro);
            if (elist != null && !elist.isEmpty()) {
                // eliminamos referencias.
                filtro = new IVCTOAbonadoCCDTO();
                IVCTOAbonadoCCDTO item = elist.get(0);

                filtro.setEstado(EstadosPuertosCTOEnum.BAJA.getValue());
                filtro.setCto(item.getCto());
                filtro.setPuerto(item.getPuerto());
                filtro.setDescription(String.valueOf(dto.getCliente().getId()) + " - " + dto.getTxtTerminal() + " - "
                        + DireccionFormatter.generarDireccion(dto.getDireccion(),
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE)));

                ivCTOAbonadoCCBusiness.modify(filtro);
            }

            if (dto.getCto().getCto() != null && dto.getCto().getCto().getId() != null && dto.getCto().getPuerto() != null) {
                dto.setDescription("");
                dto.getCto().setAbonado(dto);
                dto.getCto().setEstado(EstadosPuertosCTOEnum.OCUPADO.getValue());
                dto.getCto().setFecIntro(new Date());
                ivCTOAbonadoCCBusiness.modify(dto.getCto());
            }
        }

        if (dto.getPenalizacion() != null && dto.getPenalizacion().getPenalizacion() != null) {
            if (Boolean.TRUE.equals(dto.getPenalizacion().getEliminar())) {
                dto.getPenalizacion().setCodAbonado(dto.getId());
                penalizacionAbonadoCCBusiness.delete(dto.getPenalizacion());
            } else {
                if (dto.getPenalizacion().getPenalizacion().getId() != null
                        && !penalizacionAbonadoCCBusiness.exists(new PenalizacionAbonadoCCDTO(dto.getId()))) {
                    dto.getPenalizacion().setCodAbonado(dto.getId());
                    penalizacionAbonadoCCBusiness.create(dto.getPenalizacion());
                }
            }
        }

        ClienteCCDTO cli = null;
        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto);
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        cli = dto.getCliente();
        dto.setCliente(null);// quitamos los datos del cliente no nos interesan. Ahorramos espacio en toString
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        dto.setCliente(cli);// restauramos el cliente
        logDTO.setCodCliente(String.valueOf(cli.getId()));
        logCCBusiness.create(logDTO);

        if (dto.getNoIndex() == null || Boolean.FALSE.equals(dto.getNoIndex()))
            luceneClientBusiness.updateDocument(dto.getCliente());

        if (instalado) {
            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.INSTALAR_ABONADO);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_ABONADO);

        createMessage(dto, original, ConstantesMQ.Queues.EDITAR_ABONADO);

        if (instalado) {
            createMessage(dto, null, ConstantesMQ.Queues.INSTALAR_ABONADO);
        }
    }

    private void createMessage(AbonadosCCDTO dto, AbonadosCCDTO original, Long queue) throws BusinessException, RuleException, ApiException {
        if (dto.getPropagateMQ() == null || Boolean.TRUE.equals(dto.getPropagateMQ())) {
            messageMQBusiness.create(new MessageMQDTO(getBodyMessage(dto, original), new QueueMQDTO(queue)));
        }
    }

    private void createMessageAt(AbonadosCCDTO dto, AbonadosCCDTO original, Long queue, Date dateEx)
            throws BusinessException, RuleException, ApiException {
        if (dto.getPropagateMQ() == null || Boolean.TRUE.equals(dto.getPropagateMQ())) {
            if (UtilsEnum.instance.compararFechas(dateEx, new Date()) <= 0) {
                createMessage(dto, original, queue);
            } else {
                messageMQBusiness
                        .create(new MessageMQDTO(getBodyMessage(dto, original), new QueueMQDTO(queue), UtilsEnum.instance.limpiarFecha(dateEx)));
            }
        }
    }

    private String getBodyMessage(AbonadosCCDTO dto, AbonadosCCDTO original) throws BusinessException, RuleException, ApiException {
        try {
            MessageAbonadoDTO messageAbonado = new MessageAbonadoDTO();

            messageAbonado.setCodAbonado(dto.getId());

            Optional<DomainDTO> domain = obtenerDominio(dto);
            if (domain.isPresent()) {
                messageAbonado.setDomain(domain.get().getId());
            }

            if (original != null) {
                messageAbonado.setHayCambioPaquete(hayCambioPaquete(dto, original));
                messageAbonado.setHayCambioServicios(hayCambioServicio(original));
            }

            ObjectMapper mapper;
            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Include.NON_NULL);
            return mapper.writeValueAsString(messageAbonado);
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Optional<DomainDTO> obtenerDominio(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            Long domainId = getDao().obtenerDominio(dto);
            if (domainId != null) {
                DomainDTO domain = new DomainDTO();
                domain.setId(domainId);
                return Optional.of(domain);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return Optional.empty();
    }

    private void modificarServiciosCCBI(AbonadosCCDTO dto, boolean recienInstalado) throws BusinessException, RuleException, ApiException {

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {

            if (AbonadoCCUtils.debePasarBI(dto) && !recienInstalado) {

                AbonadosServicioBIDTO asbi = null;
                // primera iteracion para cambios en bi, xq no cambiamos el dto.
                // !! vamos actualizando el valor de numCiclosAplicar
                for (AbonadoServicioCCDTO ascc : dto.getServicios()) {
                    ascc.setAbonado(dto);

                    /*
                     * Pongo esto aquí porque se ha detectado abonadosServicios facturables que no estaban en BI, expongo la siguación:
                     * 
                     * - Se modificada el abonado y se añade un nuevo abonadoServicio al que no se le establece un valor a "indFacturable"
                     * 
                     * - Cuando se pregunta si "isbIndFacturable" se devuelve un false y en la otra parte del if no se hace nada ya que es condición
                     * que el id (abonadoServicio) != null, y dado que es un nuevo servicio no tiene id
                     * 
                     * - Cuando se va a aplicar los cambios en CC al comprobar que el id == null se solicita la creación donde está establecido que si
                     * indFacturabe == null se ponga por defecto a 1
                     * 
                     * - Por tanto tenemos un servicio creado en CC como indFacturable = 1 que no está en BI
                     */
                    if (ascc.getIndFacturable() == null) {
                        ascc.setIndFacturable(1);
                    }

                    if (ascc.isbIndFacturable()) {
                        asbi = new AbonadosServicioBIDTO();
                        asbi.setCodAbonado(dto.getId());
                        asbi.setCodServicio(ascc.getServicio().getId());
                        asbi.setImpServicio(ascc.getImpPrecio());
                        asbi.setIndProrrate(ascc.getIndProrrateo());
                        asbi.setNumCiclosAplicarServicio(ascc.getNumCiclosAplicar());
                        asbi.setNumContadorDesc(ascc.getNumCiclosFact());
                        asbi.setNumContadorOrig(ascc.getNumCiclosFact());
                        asbi.setNumUnidades(ascc.getNumUnidades());
                        asbi.setIndTipoDescuento(ascc.getIndTipoDescuento());
                        asbi.setNumDescuento(ascc.getNumDescuento());
                        asbi.setTxtConcepto(ascc.getTxtConcepto());
                        asbi.setTxtDescuento(ascc.getTxtDescuento());

                        if (UtilsEnum.instance.compararFechas(ascc.getFecDesde(), dto.getFecInstalacion()) <= 0) {
                            asbi.setFecDesde(dto.getFecInstalacion());
                        } else {
                            asbi.setFecDesde(ascc.getFecDesde());
                        }

                        asbi.setFecHasta(ascc.getFecHasta());

                        if (ascc.getId() == null || ascc.getId().longValue() == 0l) {
                            abonadosServicioBIBusiness.create(asbi);
                        } else {
                            AbonadoServicioCCDTO asccOriginal = abonadoServicioCCBusiness.findById(ascc);

                            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();

                            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
                            asbiFindCCMatch.setCodServicio(asccOriginal.getServicio().getId());
                            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
                            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

                            AbonadosServicioBIDTO asbiOriginal = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);

                            if (asbiOriginal == null) {
                                logger.info("Abonado Servicio BI no encontrado: {}. Se realiza la búsqueda por fecha de instalación del abonado.",
                                        asbiFindCCMatch);
                                asbiFindCCMatch.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion()));
                                asbiOriginal = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
                            }

                            // si no es facturable lo creamos
                            if (!asccOriginal.isbIndFacturable() && asbiOriginal == null) {
                                if (ascc.getFecOperacion() != null)
                                    asbi.setFecDesde(ascc.getFecOperacion());
                                abonadosServicioBIBusiness.create(asbi);
                            } else {
                                if (asbiOriginal == null)
                                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                            String.format("Abonado Servicio BI no encontrado: %s", asbiFindCCMatch.toString()));

                                // comparamso con cc, si ha cambios en cc los aplicamos en bi, en otro caso pasamos...
                                if (!asccOriginal.equalsProperties(ascc)) {

                                    asbi.setIndProrrate(asbiOriginal.getIndProrrate());

                                    if (Boolean.TRUE.equals(dto.isHistorico())) {
                                        if (Boolean.TRUE.equals(ascc.getFinalizar())) {
                                            asbiOriginal.setFecHasta(ascc.getFecHasta());
                                            abonadosServicioBIBusiness.modify(asbiOriginal);
                                        } else {
                                            if (ascc.getFecOperacion() != null) {
                                                asbiOriginal.setFecHasta(ascc.getFecOperacion());
                                                asbi.setFecDesde(ascc.getFecOperacion());
                                            } else {
                                                asbiOriginal.setFecHasta(ascc.getFecDesde());
                                            }
                                            abonadosServicioBIBusiness.modify(asbiOriginal);
                                            abonadosServicioBIBusiness.create(asbi);
                                        }
                                    } else {
                                        if (asbi.getNumContadorOrig() == null && asbiOriginal.getNumContadorOrig() == null
                                                || (asbi.getNumContadorOrig() != null && asbiOriginal.getNumContadorOrig() != null
                                                        && asbi.getNumContadorOrig().longValue() == asbiOriginal.getNumContadorOrig().longValue())) {
                                            // si no se ha cambiado mantenmos el contador
                                            asbi.setNumContadorDesc(asbiOriginal.getNumContadorDesc());
                                        }
                                        asbi.setCodSec(asbiOriginal.getCodSec());
                                        abonadosServicioBIBusiness.modify(asbi);
                                    }
                                }
                            }
                        }
                    } else {
                        // no facturable!! Los servicios no facturables no están en bi, si no existe, no hacemos nada, si existe y no es una operación
                        // historico de otro servicio facturable se borra
                        // si es con histórico se cierra la fecha fin.

                        if (ascc.getId() != null && ascc.getId().longValue() != 0l) {

                            AbonadoServicioCCDTO asccOriginal = abonadoServicioCCBusiness.findById(ascc);

                            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();

                            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
                            asbiFindCCMatch.setCodServicio(asccOriginal.getServicio().getId());
                            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
                            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

                            AbonadosServicioBIDTO asbiOriginal = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);

                            if (asbiOriginal == null) {
                                logger.info("Abonado Servicio BI no encontrado: {}. Se realiza la búsqueda por fecha de instalación del abonado.",
                                        asbiFindCCMatch);
                                asbiFindCCMatch.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion()));
                                asbiOriginal = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
                            }

                            if (asccOriginal.isbIndFacturable() && asbiOriginal == null)
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                        "Abonado Servicio BI no encontrado: " + asbiFindCCMatch.toString());

                            if (asbiOriginal != null) {
                                if (Boolean.TRUE.equals(dto.isHistorico())) {
                                    asbiOriginal.setFecHasta(dto.getFechaOperacion());
                                    abonadosServicioBIBusiness.modify(asbiOriginal);
                                } else {
                                    abonadosServicioBIBusiness.delete(asbiOriginal);
                                }
                            }
                        }
                    }
                }
            }

            // segunda iteración cambios en cc; sólo se hace este if cuando se instala el abonado en esta petición
            for (AbonadoServicioCCDTO ascc : dto.getServicios()) {
                ascc.setAbonado(dto);
                // si el historico está activado se guarda la información. id de servicio abonado cod_s
                if (ascc.getId() == null || ascc.getId().longValue() == 0l) {
                    abonadoServicioCCBusiness.create(ascc);
                } else {
                    AbonadoServicioCCDTO asccOriginal = abonadoServicioCCBusiness.findById(ascc);
                    if (!asccOriginal.equalsProperties(ascc)) {
                        if (Boolean.TRUE.equals(dto.isHistorico())) {
                            if (Boolean.TRUE.equals(ascc.getFinalizar())) {
                                asccOriginal.setFecHasta(ascc.getFecHasta());
                                abonadoServicioCCBusiness.modify(asccOriginal);
                            } else {

                                if (ascc.getFecOperacion() != null) {
                                    if (UtilsEnum.instance.compararFechas(ascc.getFecOperacion(), asccOriginal.getFecDesde()) < 0) {
                                        throw new RuleException(
                                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_FECHA_OPERACION,
                                                        StringUtils.isBlank(ascc.getTxtConcepto()) ? asccOriginal.getServicio().getName()
                                                                : ascc.getTxtConcepto()));
                                    }

                                    asccOriginal.setFecHasta(ascc.getFecOperacion());
                                    ascc.setFecDesde(ascc.getFecOperacion());
                                } else {
                                    asccOriginal.setFecHasta(ascc.getFecDesde());
                                }
                                abonadoServicioCCBusiness.modify(asccOriginal);
                                abonadoServicioCCBusiness.create(ascc);
                            }
                        } else {
                            abonadoServicioCCBusiness.modify(ascc);
                        }
                    }
                }
            }
        }
    }

    /**
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     * @return devuelve instalado a true si acaba de instalar el abonado, si ya estaba devuelve false
     * @throws ApiException
     */
    private boolean instalarYmodificarBIAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        // aplicamos los cambios en bi
        boolean instalado = false;
        if (AbonadoCCUtils.debePasarBI(dto)) {

            AbonadosBIDTO abdto = abonadosBIBusiness.findById(new AbonadosBIDTO(dto.getId()), false);

            // No existe, lo creamos
            if (abdto == null || abdto.getId() == null) {

                instalarBIAbonado(dto);

                if (!paramDescTarifCompatible()) {
                    // añadimos los descuentos tarifarios
                    AbonadosCCDTO abonado = new AbonadosCCDTO();
                    abonado.setCodSec(1l);
                    abonado.setId(dto.getId());
                    abonado.setDescuentosTarif(dto.getDescuentosTarif());
                    actualizarDescuentosTarifarios(abonado);
                }
                instalado = true;

            } else {
                // update. abonado
                // update servicios... (añadir un servicio q no está, acutalizar uno existente, eliminar un existen por marca no facturado)
                if (Boolean.TRUE.equals(dto.getModificado())) {
                    if (dto.getCiclo() != null) {
                        abdto.setCodCiclo(dto.getCiclo().getId());
                    } else {
                        abdto.setCodCiclo(null);
                    }
                    if (dto.getIndCtafacturable() != null) {
                        abdto.setCodCtafacturable(dto.getIndCtafacturable().longValue());
                    } else {
                        abdto.setCodCtafacturable(null);
                    }
                    abdto.setCodPrepago(dto.getCodPrepago());
                    abdto.setTxtTerminal(StringUtils.trim(dto.getTxtTerminal()));

                    if (dto.getPaquete() != null) {
                        abdto.setCodPaqueteservicio(dto.getPaquete().getId());
                    } else {
                        abdto.setCodPaqueteservicio(null);
                    }
                    if (dto.getAgrupaciones() != null) {
                        abdto.setCodAgrupaciondescuentos(dto.getAgrupaciones().getId());
                    } else {
                        abdto.setCodAgrupaciondescuentos(null);
                    }
                    if (dto.getPlanTarifario() != null) {
                        abdto.setCodPatrontasable(dto.getPlanTarifario().getCodPlantarif());
                    } else {
                        abdto.setCodPatrontasable(null);
                    }
                    if (dto.getDescuentosTarif() != null && !dto.getDescuentosTarif().isEmpty()) {
                        abdto.setCodPatrontasableDescuento(dto.getDescuentosTarif().get(0).getDescuento().getId());
                    } else {
                        abdto.setCodPatrontasableDescuento(null);
                    }

                    if (dto.isHistorico()) {
                        abdto.setFecOperacion(dto.getFechaOperacion());
                        abdto.setIndActuacion(IndicadorActuacion.FACTURACION_NORMAL.getValue());
                    }
                    abonadosBIBusiness.modify(abdto);

                    if (!paramDescTarifCompatible()) {
                        // añadimos los descuentos tarifarios
                        AbonadosCCDTO abonado = new AbonadosCCDTO();
                        abonado.setId(dto.getId());
                        try {
                            abonado.setCodSec(getDao().consultaSecEnBIAbonado(abonado));
                        } catch (Exception e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                        }
                        abonado.setDescuentosTarif(dto.getDescuentosTarif());
                        actualizarDescuentosTarifarios(abonado);
                    }
                }
            }
        }

        return instalado;
    }

    private void actualizarConsumosMinimos(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getConsumosMinimos() != null && !dto.getConsumosMinimos().isEmpty()) {
            for (AbonadoConsumoMinimoCCDTO item : dto.getConsumosMinimos()) {
                if (item.getCodAbonado() == null || item.getCodSec() == null || item.getCodCliente() == null) {
                    item.setCodAbonado(dto.getId());
                    item.setCodCliente(dto.getCliente().getId());
                    abonadoConsumoMinimoCCBusiness.create(item);
                }
            }
        }

        if (dto.getConsumosMinimosBorrar() != null && !dto.getConsumosMinimosBorrar().isEmpty()) {
            for (AbonadoConsumoMinimoCCDTO item : dto.getConsumosMinimosBorrar()) {
                item.setCodAbonado(dto.getId());
                abonadoConsumoMinimoCCBusiness.delete(item);
            }
        }
    }

    private void actualizarDescuentosTarifarios(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        List<AbonadosDescTarifCCDTO> toCreate = null;
        List<AbonadosDescTarifCCDTO> toDelete = null;
        List<AbonadosDescTarifCCDTO> listAbonadosDescuentos = null;
        boolean existe = false;

        if (dto.getDescuentosTarif() != null) {
            toCreate = new ArrayList<>();
            toDelete = new ArrayList<>();
            listAbonadosDescuentos = abonadosDescTarifCCBusiness.find(new AbonadosDescTarifCCDTO(dto, null));

            if (listAbonadosDescuentos != null) {
                // filtramos recorriendo los que hay actualmente en bbdd, si no han sido seleccionados se añaden para eliminar.
                for (AbonadosDescTarifCCDTO item : listAbonadosDescuentos) {
                    existe = false;
                    for (AbonadosDescTarifCCDTO actual : dto.getDescuentosTarif()) {
                        if (item.getDescuento().getId().equals(actual.getDescuento().getId())) {
                            existe = true;
                            break;
                        }
                    }

                    if (!existe) {
                        toDelete.add(item);
                    }
                }

                // filtramos y nos quedamos con aquellos que sean nuevos.
                for (AbonadosDescTarifCCDTO actual : dto.getDescuentosTarif()) {
                    existe = false;
                    for (AbonadosDescTarifCCDTO item : listAbonadosDescuentos) {
                        if (item.getDescuento().getId().equals(actual.getDescuento().getId())) {
                            existe = true;
                            break;
                        }
                    }

                    if (!existe) {
                        toCreate.add(actual);
                    }
                }
            }

            if (toCreate != null && !toCreate.isEmpty()) {
                for (AbonadosDescTarifCCDTO item : toCreate) {
                    item.setAbonado(dto);
                    abonadosDescTarifCCBusiness.create(item);
                }
            }

            if (toDelete != null && !toDelete.isEmpty()) {
                for (AbonadosDescTarifCCDTO item : toDelete) {
                    item.setAbonado(dto);
                    abonadosDescTarifCCBusiness.delete(item);
                }
            }
        }
    }

    @Override
    protected void beforeDelete(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        checkBeforeDelete(dto);

        deleteSubscriberRel(dto);

        abonadoGolixCCBusiness.abonadosCCBusinessBeforeDelete(dto);
        abonadoGolixVoipCCBusiness.abonadosCCBusinessBeforeDelete(dto);
    }

    private void checkBeforeDelete(AbonadosCCDTO abonado) throws RuleException, BusinessException {

        StringBuilder txtTerminalChilds = new StringBuilder();

        AbonadosCCDTO rootSubscriber = new AbonadosCCDTO(abonado.getId());
        rootSubscriber.setTxtTerminal(abonado.getTxtTerminal());
        writeTxtTerminalChilds(txtTerminalChilds, rootSubscriber);

        if (!txtTerminalChilds.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_DELETE_WITH_CHILDS,
                    abonado.getTxtTerminal() != null ? abonado.getTxtTerminal() : String.valueOf(abonado.getId()), txtTerminalChilds.substring(2)));
        }

        Long total = 1l;
        try {
            total = getDao().comprobarLlamadasAntesDeBorrar(abonado);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (total != null && total.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_LLAMADAS_ELIMINAR_CON_LLAMADAS));
        }
    }

    private void writeTxtTerminalChilds(StringBuilder abonadosAsociados, AbonadosCCDTO dto) throws RuleException, BusinessException {

        if (dto.getCodAbonadoPadre() != null)
            abonadosAsociados.append(", ").append(dto.getTxtTerminal());

        dto.setSubscribersChild(getChilds(new AbonadosCCDTO(dto.getId())));

        if (dto.getSubscribersChild() != null && !dto.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO child : dto.getSubscribersChild()) {
                if (child.getFecBaja() == null) {
                    writeTxtTerminalChilds(abonadosAsociados, child);
                }
            }
        }
    }

    private void deleteSubscriberRel(AbonadosCCDTO dto) throws BusinessException {
        try {

            // BI
            getDao().deleteBIAbonadoServicios(dto);
            getDao().deleteBIAbonado(dto);
            getDao().deleteAbonadoCargosExtra(dto);

            // CC
            getDao().deleteAbonadosOBS(dto);
            getDao().deleteAbonadoServicios(dto);
            getDao().deleteAbonadoConumoMinimo(dto);
            getDao().deleteDescuentoTarifario(dto);
            getDao().deleteAbonadoAtributo(dto);

            // Eliminamos los artículos asociados al abonado, no podemos hacerlo con un delele directamente ya que, al eliminar los artículo hay
            // que restablecer el almacen.
            List<AbonadoArticuloCCDTO> listAbonadoArticulo = abonadoArticuloCCBusiness.find(new AbonadoArticuloCCDTO(dto.getId()));
            for (AbonadoArticuloCCDTO abonadoArticuloLoop : listAbonadoArticulo) {

                abonadoArticuloLoop.setAbonado(dto);

                abonadoArticuloCCBusiness.delete(abonadoArticuloLoop);
            }

            // INCIDENCIAS
            getDao().eliminarReferenciasIncidencias(dto);

            // ARTICULOS
            getDao().eliminarReferenciasStock(dto);

            // DIRECCIONES NO USADAS
            getDao().deleteDireccionAbonado(dto);
        } catch (SQLException | GossanMapperException | RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterDelete(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        gestionarPenalizaciones(dto, new Date());

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto);
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logCCBusiness.create(logDTO);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_ABONADO);

        createMessage(dto, null, ConstantesMQ.Queues.ELIMINAR_ABONADO);
    }

    @Override
    protected void beforeFindById(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFindById(dto);

        if (dto.getCliente() == null) {
            dto.setCliente(new ClienteCCDTO());
        }

        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            dto.getCliente().setListadoDominio(user.getDominios());
        }
    }

    @Override
    protected void afterFindById(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null) {
            List<PenalizacionAbonadoCCDTO> penalizaciones = penalizacionAbonadoCCBusiness.find(new PenalizacionAbonadoCCDTO(dto.getId()));
            if (penalizaciones != null && !penalizaciones.isEmpty()) {
                dto.setPenalizacion(penalizaciones.get(0));
            }

            if (paramDescTarifCompatible()) {
                AbonadosDescTarifCCDTO descuento = new AbonadosDescTarifCCDTO(new AbonadosCCDTO(dto.getId()), dto.getDescuentoTarifario());
                dto.setDescuentosTarif(new ArrayList<>());
                dto.getDescuentosTarif().add(descuento);
            } else {
                if (dto.getPlanTarifario() != null && !StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
                    dto.setDescuentosTarif(abonadosDescTarifCCBusiness.find(new AbonadosDescTarifCCDTO(new AbonadosCCDTO(dto.getId()), null)));
                }
            }

            dto.setAtributos(abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(dto)));

            abonadoGolixCCBusiness.abonadosCCBusinessAfterFindById(dto);
            abonadoGolixVoipCCBusiness.abonadosCCBusinessAfterFindById(dto);
        }
    }

    @Override
    public List<AbonadosCCDTO> findFineGranular(AbonadosCCDTO criteria, boolean showDescTarif) throws BusinessException, RuleException, ApiException {
        List<AbonadosCCDTO> list = null;

        if (criteria != null) {
            try {
                if (criteria.getLimiteQuery() == null)
                    criteria.setLimiteQuery(LIMIT_SUBSCRIBER);

                if (criteria.getFpaquetes() != null && criteria.getFpaquetes().isEmpty()) {
                    criteria.setFpaquetes(null);
                }
                if (criteria.getFservicios() != null && criteria.getFservicios().isEmpty()) {
                    criteria.setFservicios(null);
                }

                if (criteria.getCliente() == null) {
                    criteria.setCliente(new ClienteCCDTO());
                }

                GosUserDTO gu = contextApp.getUser();
                if (gu.getDominios() != null) {
                    criteria.getCliente().setListadoDominio(gu.getDominios());
                }

                list = getDao().findFineGranular(criteria);

                if (showDescTarif && list != null) {
                    for (AbonadosCCDTO a : list) {
                        a.setDescuentosTarif(abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(new AbonadosDescTarifCCDTO(a, null)));
                    }
                }
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "criterio nulo");
        }

        return list;
    }

    @Override
    public List<AbonadosCCDTO> threadFindGranular(AbonadosCCDTO criteria) throws BusinessException {
        List<AbonadosCCDTO> list = null;

        if (criteria != null) {
            try {
                if (criteria.getFpaquetes() != null && criteria.getFpaquetes().isEmpty()) {
                    criteria.setFpaquetes(null);
                }
                if (criteria.getFservicios() != null && criteria.getFservicios().isEmpty()) {
                    criteria.setFservicios(null);
                }
                list = getDao().findFineGranular(criteria);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "criterio nulo");
        }

        return list;
    }

    @Override
    public Date obtenerFecDesdeInicial(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros - fecdesdeinicial");
        }
        try {
            return getDao().obtenerFecDesdeInicial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    /**
     * Aplica la baja al codsec vigente en funcion de la fecha baja y elimina a partir de ese codsec las versiones a futuro.
     * 
     * Descrip: Cuando se realiza una baja del abonado, si este tiene histórico se eliminan todas las versiones posteriores a la fecha de baja. Lo
     * mismo ocurre con los abonados servicios es decir, borra todos los q tengan fdesde superior o igual a la fbaja y modifica la fhasta de aquellos
     * que tengan fhasta superior o igual a la fbaja.
     */
    @Override
    public void bajaAbonado(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        AbonadosCCDTO dtoBD = findById(new AbonadosCCDTO(abonado.getId()));

        validarBajaAbonado(abonado, dtoBD);

        abonado = setupBajaAbonado(abonado);

        boolean borradoDirecto = false;// para aquellos abonados con fecha superior al año 4000
        try {
            if (abonado.getFecDesde() == null || UtilsEnum.instance.compararFechas(abonado.getFecDesde(),
                    new SimpleDateFormat(Constantes.DateFormat.EU_DATE).parse("01/01/4000")) < 0) {
                // recuperamos el máximo codsec vigente
                Long codSecVigente = getDao().consultaAbonadoVigenteFecBaja(abonado);
                if (codSecVigente == null) {
                    throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_VIGENCIA,
                            new SimpleDateFormat(Constantes.DateFormat.EU_DATE).format(abonado.getFecBaja()));
                }
                abonado.setCodSec(codSecVigente);
            } else {
                borradoDirecto = true;
            }
        } catch (RuleException re) {
            throw re;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        // Almaceno la fecha de instalación para restaurarla posteriormente
        Date fecInstalacion = abonado.getFecInstalacion();

        abonado.getAbonadoObs().setFecOperacion(new Date());

        try {
            if (abonado.getFecInstalacion() != null && UtilsEnum.instance.compararFechas(abonado.getFecBaja(), abonado.getFecInstalacion()) < 0)
                abonado.setFecInstalacion(null); // desinstalamos

            abonadoObsCCBusiness.create(abonado.getAbonadoObs());

            abonado.setCodPassTokenSave(System.currentTimeMillis());

            int baja = -1;

            if (!borradoDirecto) {
                baja = getDao().bajaLogica(abonado);
            } else {
                baja = getDao().bajaLogicaCodSec(abonado);
            }

            if (baja <= 0)
                throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_BAJA_LOGICA_SIN_VERSION);

            // eliminamos los registros a futuros
            getDao().deletePostBajaLogica(abonado);

            abonadoServicioCCBusiness.deleteServiciosNoVinculados(new AbonadoServicioCCDTO(abonado));
        } catch (RuleException re) {
            throw re;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        // restauramos la fecha de instalación por si estamos tratando una desinstalación y la hemos puesto a null
        abonado.setFecInstalacion(fecInstalacion);

        // Trasalado a bi
        if (AbonadoCCUtils.debePasarBI(abonado)) {
            if (abonado.getFecInstalacion() != null && UtilsEnum.instance.compararFechas(abonado.getFecBaja(), abonado.getFecInstalacion()) < 0) {
                // la fecha de baja es inferior a la fecha de instalacion
                try {
                    abonado.setFecInstalacion(null);
                    getDao().deleteBIAbonado(abonado);
                    getDao().deleteBIAbonadoServicios(abonado);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(abonado), e));
                }
            } else {
                AbonadosBIDTO abbi = new AbonadosBIDTO();
                abbi.setId(abonado.getId());
                abbi.setFecHasta(abonado.getFecBaja());
                abonadosBIBusiness.baja(abbi);
            }
        }

        ivCTOAbonadoCCBusiness.baja(IVCTOAbonadoCCDTO.builder().abonado(findById(abonado)).build());

        logOperacionBajaAbonado(abonado);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.BAJA_ABONADO);

        alarmaProvisionBaja(abonado);

        gestionarPenalizaciones(abonado, abonado.getFecBaja());

        contextoAccion.obtenerAccionBaja().realizarAccion(abonado);

        bajaHijosAbonado(abonado);

        provisionParaBajaAbonado(abonado);
    }

    private void logOperacionBajaAbonado(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        LogCCDTO log = LogCCBusiness.getAbonadoASLogCCBusiness(abonado);

        log.setTxtOperacion(ILogCCBusiness.OPERACION.BAJA_ABONADO.name());
        log.setTxtDetalle("Fecha Baja: " + abonado.getFecBaja());
        log.setClass(AbonadosCCBusiness.class);

        logCCBusiness.create(log);
    }

    private void alarmaProvisionBaja(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALARMA_PROVISION_BAJA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            AlarmasRADTO alarma = new AlarmasRADTO();

            alarma.setCliente(abonado.getCliente());
            alarma.setCodAbonado(abonado.getId());
            alarma.setFecIntro(abonado.getFecBaja());
            alarma.setBoolCorteSoftsitch(1);
            alarma.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR_ALARMA_CLIENTE);
            alarma.setCodProvision(Long.parseLong(param.getValor()));
            alarma.setNumIntentosSnmp(0l);
            alarma.setPeriodo(new PeriodosBIDTO(0l));
            alarma.setNumCaducidad(1l);
            alarma.setImpAlarma(0d);
            alarma.setTxtDirmail("GOSSAN");
            alarma.setTxtSubject("Baja provision");
            alarma.setCodTipAlarma(0l);

            alarmasRABusiness.create(alarma);
        }
    }

    private void validarBajaAbonado(AbonadosCCDTO dto, AbonadosCCDTO oldDto) throws RuleException, ApiException, BusinessException {
        if (!gosSecurity.tienePermiso(GosPermisosEnum.BAJA_ABONADO))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (dto.getFecBaja() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, FEC_BAJA);

        if (dto.getAbonadoObs() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS);

        if (dto.getAbonadoObs().getMotivo() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO);

        if (dto.getAbonadoObs().getMotivo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO_ID);

        if (oldDto.getCodPassToken() != null) {
            if (dto.getCodPassToken() == null)
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_PASS_TOKEN);

            if (!oldDto.getCodPassToken().equals(dto.getCodPassToken()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD);
        }

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FECHA_BAJA_MINMES);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(Calendar.DAY_OF_MONTH, 1);
            gc.add(Calendar.DAY_OF_YEAR, -1);

            if (UtilsEnum.instance.compararFechas(dto.getFecBaja(), gc.getTime()) <= 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_MES_ACTUAL));
        }
    }

    private AbonadosCCDTO setupBajaAbonado(AbonadosCCDTO abonado) throws BusinessException {
        AbonadosCCDTO abonadoBD = getMinimalById(abonado);

        abonadoBD.setFecBaja(UtilsEnum.instance.limpiarFecha(abonado.getFecBaja()));
        abonadoBD.setPropagateMQ(abonado.getPropagateMQ());
        abonadoBD.setAbonadoObs(abonado.getAbonadoObs());
        abonadoBD.getAbonadoObs().setAbonado(abonadoBD);

        if (abonado.getAbonadoObs().getOperacion() == null) {
            abonadoBD.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.BAJA);
        } else {
            abonadoBD.getAbonadoObs().setOperacion(abonado.getAbonadoObs().getOperacion());
        }

        // Si el abonado tiene alguna penalización, en el atributo generarCargo se indica si hay que hacer una factura inmediata o cargo extra
        if (abonado.getPenalizacion() != null) {
            abonadoBD.setPenalizacion(new PenalizacionAbonadoCCDTO());
            abonadoBD.getPenalizacion().setGenerarCargo(abonado.getPenalizacion().getGenerarCargo());
        }

        return abonadoBD;
    }

    private void gestionarPenalizaciones(AbonadosCCDTO dto, Date fechaAplicacion) throws BusinessException, RuleException, ApiException {

        List<PenalizacionAbonadoCCDTO> penalizacionAbonadoList = penalizacionAbonadoCCBusiness.find(new PenalizacionAbonadoCCDTO(dto.getId()));

        if (penalizacionAbonadoList != null && !penalizacionAbonadoList.isEmpty()) {
            PenalizacionAbonadoCCDTO penalizacionAbonado = penalizacionAbonadoList.get(0);// sólo una por abonado

            penalizacionAbonado.setCodCliente(dto.getCliente().getId());

            if (!fechaAplicacion.before(penalizacionAbonado.getFecDesde())
                    && penalizacionAbonadoCCBusiness.diasRestantePenalizacion(penalizacionAbonado, fechaAplicacion) > 0) {

                if (dto.getPenalizacion() != null && dto.getPenalizacion().getGenerarCargo() != null
                        && dto.getPenalizacion().getGenerarCargo().equals(PenalizacionAbonadoGenerarCargoEnum.CARGO_EXTRA)) {

                    CargosBIDTO cargoExtra = new CargosBIDTO();
                    cargoExtra.setCodCliente(penalizacionAbonado.getCodCliente());
                    cargoExtra.setConcepto(new ConceptosBIDTO(penalizacionAbonado.getPenalizacion().getCodConcepto()));
                    cargoExtra.setNumUnidades(1d);
                    cargoExtra
                            .setImpCargo(penalizacionAbonadoCCBusiness.calcularImportePenalizacionSinImpuestos(penalizacionAbonado, fechaAplicacion));

                    if (fechaAplicacion.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isBefore(LocalDate.now().plusMonths(1l))) {
                        cargoExtra.setPeriodo(periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(
                                PeriodosBIDTO.builder().codCliente(penalizacionAbonado.getCodCliente()).build()));
                    } else {

                        List<PeriodosBIDTO> periodos = periodosBIBusiness
                                .obtenerPeriodoFechaCliente(PeriodosBIDTO.builder().codCliente(penalizacionAbonado.getCodCliente())
                                        .fecDesde(Date.from(fechaAplicacion.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().minusMonths(1)
                                                .atStartOfDay(ZoneId.systemDefault()).toInstant()))
                                        .build());
                        if (periodos != null && !periodos.isEmpty())
                            cargoExtra.setPeriodo(periodos.get(0));
                    }
                    cargoExtra.setTxtConcepto(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_TXT_PERMANENCIA_PENALIZACION,
                            penalizacionAbonado.getPenalizacion().getName()));

                    cargoExtra.setNumCargo(1l);
                    cargoExtra.setIndDebe(1);
                    cargoExtra.setCodModulo(1l);
                    cargoExtra.setFecCargos(fechaAplicacion);
                    cargoExtra.setNumFactinterno(0l);
                    cargoExtra.setIndFacturable(1);
                    cargosBIBusiness.create(cargoExtra);

                } else {
                    if (!facturaBIBusiness.comprobarEstadoProceso()) {
                        facturaBIBusiness.arrancarProceso();
                    }
                    FacturaBIDTO factura = new FacturaBIDTO();
                    FacturaConceptoBIDTO concepto = new FacturaConceptoBIDTO();
                    concepto.setCodConcepto(penalizacionAbonado.getPenalizacion().getCodConcepto());
                    concepto.setDesConcepto(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_TXT_PERMANENCIA_PENALIZACION,
                            penalizacionAbonado.getPenalizacion().getName()));
                    ClientesBIDTO bcliente = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCliente().getId()));
                    factura.setCodCliente(dto.getCliente().getId());
                    factura.setId(null);
                    factura.setNumFactura(null);
                    factura.setFecVencimiento(new Date());
                    factura.setFecEmision(new Date());
                    factura.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
                    List<FacturaConceptoBIDTO> c = new ArrayList<>();
                    concepto.setFactura(factura);
                    concepto.setNumUnidades(1d);
                    concepto.setImpConcepto(
                            penalizacionAbonadoCCBusiness.calcularImportePenalizacionSinImpuestos(penalizacionAbonado, fechaAplicacion));
                    c.add(concepto);
                    Long numf = null;
                    try {
                        numf = facturaBIBusiness.crearFactura(bcliente, factura, c).getId();
                    } catch (Exception e) {
                        throw new RuleException(e, utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_AVISO_BAJA_CANCELADA));
                    }
                    if (numf == null || numf.longValue() < 0) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_AVISO_BAJA_CANCELADA));
                    }
                    factura = facturaBIBusiness.findHeader(new FacturaBIDTO(numf));
                    if (factura.getIndPacobros() == null || factura.getIndPacobros().intValue() < 1)
                        facturaBIBusiness.pasoACobros(new FacturaBICriteriaDTO(numf));
                }
            }
            penalizacionAbonadoCCBusiness.delete(penalizacionAbonado);
        }
    }

    private void bajaHijosAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        List<AbonadosCCDTO> listChilds = getChilds(dto);

        if (listChilds != null && !listChilds.isEmpty()) {
            for (AbonadosCCDTO child : listChilds) {
                if (child.getFecBaja() == null) {
                    child.setFecBaja(dto.getFecBaja());
                    child.setAbonadoObs(dto.getAbonadoObs());
                    child.setPropagateMQ(dto.getPropagateMQ());
                    bajaAbonado(child);
                }
            }
        }
    }

    private void provisionParaBajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
        boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

        if (activeAleaOnOff && !StringUtils.isBlank(dto.getIdProvision()) && dto.getCodProvision() != null) {
            AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
            accion.setFecEjecucion(dto.getFecBaja());
            accion.setFecIntro(new Date());
            accion.setIndAccion(TipoAccionProgramada.DESACTIVAR.getValue());
            accion.setIndAjuste(0);
            accion.setCodProvision(dto.getCodProvision());
            accion.setTxtRequest(createJSONObject(dto));
            accionesProgramadasPRBusiness.create(accion);
        }

        if (dto.getPropagateMQ() == null || Boolean.TRUE.equals(dto.getPropagateMQ())) {
            if (provisionStatus.isActive(ProvisionEnum.ATENEA) && esAbonadoAtenea(dto) && esBajaInmediata(dto)) {
                dismissSubscriber(dto);
            } else {
                createMessageAt(dto, null, ConstantesMQ.Queues.BAJA_ABONADO, dto.getFecBaja());
            }
        }
    }

    private boolean esBajaInmediata(AbonadosCCDTO dto) {
        return UtilsEnum.instance.compararFechas(dto.getFecBaja(), new Date()) <= 0;
    }

    private boolean esAbonadoAtenea(AbonadosCCDTO subscriber) {
        return subscriber.getCodProvision() != null && subscriber.getCodProvision().equals(ProvisionEnum.ATENEA.getValue())
                && UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal());
    }

    @Override
    public List<AbonadosCCDTO> getChilds(AbonadosCCDTO dto) throws BusinessException {
        try {
            return getDao().getChilds(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void updateLockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));
        }
        try {
            getDao().updateLockStatus(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private String createJSONObject(AbonadosCCDTO dto) {
        return "{\"id\":\"" + dto.getIdProvision() + "\",\"cliente\":\"" + dto.getCliente().getId() + "\",\"abonado\":\"" + dto.getId() + "\"}";
    }

    @Override
    public Long consultaVersionesAbonadoPostFecBaja(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getFecBaja() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            dto.setFecBaja(UtilsEnum.instance.limpiarFecha(dto.getFecBaja()));
            return getDao().consultaVersionesAbonadoPostFecBaja(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Long consultaAbonadoVigenteFecBaja(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecBaja() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        // la fecha de posicionarse en las 00:00:00
        dto.setFecBaja(UtilsEnum.instance.limpiarFecha(dto.getFecBaja()));

        try {
            return getDao().consultaAbonadoVigenteFecBaja(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AbonadosCCDTO> obtenerAbonadosCombo(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            return getDao().obtenerAbonadosCombo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void anularBajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.BAJA_ABONADO))
            throw new RuleException(FinalKeyPropertiesEnum.FALTAN_PERMISOS);

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        AbonadosCCDTO dtoBDBeforeAnularBaja = findById(new AbonadosCCDTO(dto.getId()));

        if (dtoBDBeforeAnularBaja.getCodPassToken() != null) {
            if (dto.getCodPassToken() == null)
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_PASS_TOKEN);

            if (!dtoBDBeforeAnularBaja.getCodPassToken().equals(dto.getCodPassToken()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD);
        }

        if (existeTxtTerminal(dtoBDBeforeAnularBaja))
            throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_TXT_TERMINAL_ANULAR);

        if (abonadoConClienteBaja(dtoBDBeforeAnularBaja) > 0)
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_CLIENTE_EN_BAJA);

        dtoBDBeforeAnularBaja.setCodPassTokenSave(System.currentTimeMillis());

        try {
            getDao().anularBajaAbonado(dtoBDBeforeAnularBaja);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        AbonadosCCDTO dtoBDAfterAnularBaja = findById(new AbonadosCCDTO(dtoBDBeforeAnularBaja.getId()));

        if (dtoBDAfterAnularBaja != null && AbonadoCCUtils.debePasarBI(dtoBDAfterAnularBaja)) {
            AbonadosBIDTO abonadoBI = new AbonadosBIDTO();
            abonadoBI.setId(dtoBDBeforeAnularBaja.getId());
            abonadoBI.setFecHasta(dtoBDBeforeAnularBaja.getFecBaja());
            abonadosBIBusiness.anularBaja(abonadoBI);
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setCodAbonado(dtoBDBeforeAnularBaja.getId());
        cargosBIBusiness.rehabilitarAbonadoCargos(cargos);

        LogCCDTO entrada = LogCCBusiness.getAbonadoASLogCCBusiness(dtoBDBeforeAnularBaja);
        entrada.setTxtOperacion(ILogCCBusiness.OPERACION.ANULAR_BAJA_ABONADO.name());
        entrada.setClass(AbonadosCCBusiness.class);
        logCCBusiness.create(entrada);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ANULAR_BAJA_ABONADO);

        eliminarBajaProvision(dtoBDBeforeAnularBaja);

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
        boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

        if (activeAleaOnOff && !StringUtils.isBlank(dtoBDBeforeAnularBaja.getIdProvision()) && dtoBDBeforeAnularBaja.getCodProvision() != null) {
            AccionesProgramadasPRDTO filtro = new AccionesProgramadasPRDTO();
            filtro.setTxtRequest(createJSONObject(dtoBDBeforeAnularBaja));
            filtro.setIndAjuste(0);
            List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {
                for (AccionesProgramadasPRDTO a : list) {
                    if (a.getIndError() == null && UtilsEnum.instance.compararFechas(a.getFecEjecucion(), new Date()) >= 0)
                        accionesProgramadasPRBusiness.delete(a);
                }
            }

            AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
            accion.setFecEjecucion(new Date());
            accion.setFecIntro(new Date());
            accion.setIndAccion(TipoAccionProgramada.ACTIVAR.getValue());
            accion.setIndAjuste(0);
            accion.setCodProvision(dtoBDBeforeAnularBaja.getCodProvision());
            accion.setTxtRequest(createJSONObject(dtoBDBeforeAnularBaja));
            accionesProgramadasPRBusiness.create(accion);
        }

        createMessage(dtoBDBeforeAnularBaja, null, ConstantesMQ.Queues.ANULAR_BAJA_ABONADO);
    }

    @Override
    public void rehabilitarAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.BAJA_ABONADO))
            throw new RuleException(FinalKeyPropertiesEnum.FALTAN_PERMISOS);

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (dto.getFecBaja() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, FEC_BAJA);

        if (dto.getAbonadoObs() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS);

        if (dto.getAbonadoObs().getFecOperacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS_FEC_OPERACION);

        if (dto.getAbonadoObs().getMotivo() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO);

        if (dto.getAbonadoObs().getMotivo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO_ID);

        Date fecOperacion = UtilsEnum.instance.limpiarFecha(dto.getAbonadoObs().getFecOperacion());

        // recuperamos de BD
        AbonadosCCDTO dtoBD = findById(new AbonadosCCDTO(dto.getId()));

        if (dtoBD.getCodPassToken() != null) {
            if (dto.getCodPassToken() == null)
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_PASS_TOKEN);

            if (!dtoBD.getCodPassToken().equals(dto.getCodPassToken()))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD);
        }

        // validaciones de entidad:
        if (dtoBD.getFecBaja() == null)
            throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_NO_ESTA_DE_BAJA);

        // no se pueden permitir rehabilitación el mismo día genera problemas al facturar
        if (UtilsEnum.instance.compararFechas(dtoBD.getFecBaja(), fecOperacion) >= 0)
            throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_REHABILITAR_VALIDA_FECHA,
                    new SimpleDateFormat(Constantes.DateFormat.EU_DATE).format(dtoBD.getFecBaja()));

        if (existeTxtTerminal(dtoBD))
            throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_TXT_TERMINAL_REHABILITAR);

        if (!dtoBD.isInstalled())
            throw new RuleException(FinalKeyPropertiesEnum.BUSINESS_ABONADO_REHABILITAR_NO_INSTALADO);

        // comprobamos que el cliente no esté de baja
        if (abonadoConClienteBaja(dtoBD) > 0)
            throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_CLIENTE_EN_BAJA);

        AbonadosCCDTO abonadoRehabilitado = null;

        dtoBD.setFecBaja(null);
        dtoBD.setFecHasta(null);
        dtoBD.setFecDesde(fecOperacion);
        dtoBD.setCodSec(dtoBD.getCodSec() + 1);
        dtoBD.setCodPassTokenSave(System.currentTimeMillis());

        try {
            abonadoRehabilitado = super.doCreate(dtoBD);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (AbonadoCCUtils.debePasarBI(abonadoRehabilitado)) {
            AbonadosBIDTO abonadoBI = new AbonadosBIDTO();
            abonadoBI.setFecDesde(fecOperacion);
            abonadoBI.setCodCliente(abonadoRehabilitado.getCliente().getId());
            abonadoBI.setId(abonadoRehabilitado.getId());
            abonadoBI.setCodCiclo(abonadoRehabilitado.getCiclo().getId());

            if (dto.getIndFacturacion() != null && dto.getIndFacturacion().intValue() == 1) {
                // Se factura el alta
                abonadoBI.setIndActuacion(IndicadorActuacion.REHABILITAR_ABONADO_CON_ALTA.getValue());
            } else {
                abonadoBI.setIndActuacion(IndicadorActuacion.REHABILITAR_ABONADO_SIN_ALTA.getValue());
            }

            abonadosBIBusiness.rehabilitar(abonadoBI);
        }

        AbonadoObsCCDTO abonadoAbs = new AbonadoObsCCDTO();
        abonadoAbs.setAbonado(abonadoRehabilitado);
        abonadoAbs.setFecOperacion(fecOperacion);
        abonadoAbs.setOperacion(AbonadoObsOperacionEnum.REHABILITAR);
        abonadoAbs.setMotivo(dto.getAbonadoObs().getMotivo());
        abonadoObsCCBusiness.create(abonadoAbs);

        LogCCDTO log = LogCCBusiness.getAbonadoASLogCCBusiness(abonadoRehabilitado);
        log.setTxtOperacion(ILogCCBusiness.OPERACION.REHABILITAR_ABONADO.name());
        log.setClass(AbonadosCCBusiness.class);
        logCCBusiness.create(log);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.REHABILITAR_ABONADO);

        eliminarBajaProvision(abonadoRehabilitado);

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
        boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

        if (activeAleaOnOff && !StringUtils.isBlank(abonadoRehabilitado.getIdProvision()) && abonadoRehabilitado.getCodProvision() != null) {
            AccionesProgramadasPRDTO accionProgramada = new AccionesProgramadasPRDTO();
            accionProgramada.setFecEjecucion(fecOperacion);
            accionProgramada.setFecIntro(new Date());
            accionProgramada.setIndAccion(TipoAccionProgramada.ACTIVAR.getValue());
            accionProgramada.setIndAjuste(0);
            accionProgramada.setCodProvision(abonadoRehabilitado.getCodProvision());
            accionProgramada.setTxtRequest(createJSONObject(abonadoRehabilitado));
            accionesProgramadasPRBusiness.create(accionProgramada);
        }

        createMessageAt(abonadoRehabilitado, null, ConstantesMQ.Queues.REHABILITAR_ABOANDO, fecOperacion);
    }

    private void eliminarBajaProvision(AbonadosCCDTO dto) throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALARMA_PROVISION_BAJA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            AlarmasRADTO alarma = new AlarmasRADTO();

            alarma.setCliente(dto.getCliente());
            alarma.setCodAbonado(dto.getId());
            alarma.setBoolCorteSoftsitch(1);
            alarma.setCodProvision(Long.parseLong(param.getValor()));
            alarmasRABusiness.borrarBaja(alarma);
        }
    }

    @Override
    public List<AbonadosCCDTO> obtenerHistoricoAbonado(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerHistoricoAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Double costeTotalPaqueteContratado(AbonadosCCDTO dto) throws BusinessException {

        CosteTotalPaqueteContratadoConsultaEnum costeTotalPaqueteContratadoConsulta = null;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COSTE_TOTAL_PAQUETE_CONTRATADO_CONSULTA);

        if (param != null) {
            costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.fromValue(Integer.parseInt(param.getValor()));
        }

        if (costeTotalPaqueteContratadoConsulta == null)
            costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.ACTUAL;

        return costeTotalPaqueteContratado(dto, costeTotalPaqueteContratadoConsulta);
    }

    @Override
    public Double costeTotalPaqueteContratado(AbonadosCCDTO abonado, CosteTotalPaqueteContratadoConsultaEnum costeTotalPaqueteContratadoConsulta)
            throws BusinessException {
        try {
            if (abonado == null || abonado.getId() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
            }

            abonado = getDao().getMinimalById(abonado);

            List<AbonadosCCDTO> impServicioList = null;
            Double impAbonado = 0d;

            if (costeTotalPaqueteContratadoConsulta == CosteTotalPaqueteContratadoConsultaEnum.ACTUAL) {
                impServicioList = getDao().costeTotalPaqueteActual(abonado);
            } else if (costeTotalPaqueteContratadoConsulta == CosteTotalPaqueteContratadoConsultaEnum.ULTIMO_COD_SEC) {
                impServicioList = getDao().costeTotalPaqueteUltimoCodSec(abonado);
            }

            // Calculo el precio del abonado sumando el importe de cada servicio
            if (impServicioList != null && !impServicioList.isEmpty()) {

                List<CuadrantesDescuentoMKDTO> cuadranteDescuentoServicioList;
                Double impServicio;
                double totalDescontarServicio;
                Map<Long, List<CuadrantesDescuentoMKDTO>> cuadrantesDescuentosPorServicios;

                if (abonado.getAgrupaciones() != null && abonado.getAgrupaciones().getId() != null) {
                    cuadrantesDescuentosPorServicios = agrupacionesMKBusiness
                            .obtenerOfertasPorServicio(AgrupacionesMKDTO.builder().id(abonado.getAgrupaciones().getId()).build());
                } else {
                    cuadrantesDescuentosPorServicios = new HashMap<>();
                }

                for (AbonadosCCDTO impServicioLoop : impServicioList) {

                    if (impServicioLoop.getImpPrecio() != null) {

                        impServicio = impServicioLoop.getImpPrecio();

                        // Si el servicio tienen un descuento tarifario lo aplico
                        cuadranteDescuentoServicioList = cuadrantesDescuentosPorServicios.get(impServicioLoop.getCodServicio());

                        if (cuadranteDescuentoServicioList != null && !cuadranteDescuentoServicioList.isEmpty()) {

                            totalDescontarServicio = 0d;

                            for (CuadrantesDescuentoMKDTO cuadranteDescuentoServicioLoop : cuadranteDescuentoServicioList) {

                                for (RegCuadranteDescuentoMKDTO regCuadranteDescuentoServicioLoop : cuadranteDescuentoServicioLoop
                                        .getRegCuadrantes()) {

                                    if (regCuadranteDescuentoServicioLoop
                                            .getIndTipoDescuento() == RegCuadranteDescuentoIndTipoDescuentoEnum.PORCENTAJE) {
                                        totalDescontarServicio += impServicio * (regCuadranteDescuentoServicioLoop.getImpDescuento() / 100);
                                    } else {
                                        totalDescontarServicio += cuadranteDescuentoServicioLoop.getRegCuadrantes().get(0).getImpDescuento();
                                    }
                                }
                            }

                            if (totalDescontarServicio > impServicio) {
                                impServicio = 0d;
                            } else {
                                impServicio = impServicio - totalDescontarServicio;
                            }
                        }

                        impServicio = impServicio * (1 + (impServicioLoop.getImpIVA() / 100));

                        if (impServicioLoop.getIndFacturacion() != null && impServicioLoop.getIndFacturacion().intValue() == 1) {
                            impAbonado = impAbonado + impServicio;
                        } else {
                            impAbonado = impAbonado - impServicio;
                        }
                    }
                }
            }

            return impAbonado;
        } catch (RuleException | SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(abonado), e));
        }
    }

    @Override
    public boolean existeTxtTerminal(AbonadosCCDTO dto) throws BusinessException, ApiException, RuleException {
        boolean existe;
        if (StringUtils.isBlank(dto.getTxtTerminal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_TERMINAL));
        }

        AbonadosCCDTO filtro = new AbonadosCCDTO(dto.getId());
        filtro.setCliente(dto.getCliente());

        if (!estaInstalado(dto)) {
            if (dto.getFecInstalacion() != null) {
                filtro.setFecDesde(dto.getFecInstalacion());
            } else {
                if (dto.getFechaOperacion() != null) {
                    filtro.setFecDesde(dto.getFechaOperacion());
                } else {
                    filtro.setFecDesde(new Date());
                }
            }
        } else {
            if (dto.getFechaOperacion() != null) {
                filtro.setFecDesde(dto.getFechaOperacion());
            } else {
                filtro.setFecDesde(new Date());
            }
        }

        try {
            filtro.setTxtTerminal(dto.getTxtTerminal());
            Long numAbonadosConTxtTerminal = getDao().existeTxtTerminal(filtro);
            existe = numAbonadosConTxtTerminal != null && numAbonadosConTxtTerminal.longValue() >= 1l;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        if (!existe) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_ABONADO_VALIDAR_TXT_TERMINAL);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                existe = validarExisteTxtTerminalMismoCliente(filtro);
            }
        }
        return existe;
    }

    private boolean estaInstalado(AbonadosCCDTO abonado) throws BusinessException {
        if (abonado == null || abonado.getId() == null)
            return false;

        List<AbonadosBIDTO> list = null;
        try {
            list = abonadosBIBusiness.find(new AbonadosBIDTO(abonado.getId()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return list != null && !list.isEmpty();
    }

    private boolean validarExisteTxtTerminalMismoCliente(AbonadosCCDTO dto) throws BusinessException, ApiException {
        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, CLIENTE_ID);
        }
        Long numAbonadosConTxtTerminal = null;
        try {
            numAbonadosConTxtTerminal = getDao().existeTxtTerminalMismocliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return numAbonadosConTxtTerminal != null && numAbonadosConTxtTerminal.longValue() >= 1l;
    }

    @Override
    public Long consultaSecEnBIAbonado(AbonadosCCDTO dto) throws BusinessException {
        Long result = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            result = getDao().consultaSecEnBIAbonado(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return result;
    }

    @Override
    public List<AbonadosCCDTO> obtenerAbonadosPlantarifario(AbonadosCCDTO dto) throws BusinessException {
        if (dto != null && dto.getCliente() != null && dto.getCliente().getId() != null) {
            try {
                return getDao().obtenerAbonadosPlantarifario(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> obtenerTodoServiciosOpcionales(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerTodoServiciosOpcionales(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarAboandoIPTV(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCodSec() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().actualizarAboandoIPTV(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadosCCDTO> getMinimalByFatherId(AbonadosCCDTO fatherSubscriber) throws BusinessException {

        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            fatherSubscriber.setCliente(new ClienteCCDTO());
            fatherSubscriber.getCliente().setListadoDominio(user.getDominios());
        }

        try {
            return getDao().getChilds(fatherSubscriber);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public AbonadosCCDTO getMinimalById(AbonadosCCDTO dto) throws BusinessException {

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getCliente() == null) {
            dto.setCliente(new ClienteCCDTO());
        }

        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            dto.getCliente().setListadoDominio(user.getDominios());
        }

        try {
            return getDao().getMinimalById(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<String> descuentosAbonado(AbonadosCCDTO dto) throws BusinessException {
        List<String> list = null;
        if (!StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
            try {
                if (paramDescTarifCompatible()) {
                    // compatible
                    list = getDao().descuentosAbonadoCompatible(dto);
                } else {
                    // modo no compatible...
                    list = getDao().descuentosAbonado(dto);
                }
            } catch (SQLException | GossanMapperException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return list;
    }

    @Override
    public void instalar(AbonadosCCDTO abonado) throws RuleException, BusinessException, ApiException {

        AbonadosCCDTO filtroPorId = new AbonadosCCDTO(abonado.getId());

        AbonadosCCDTO entity = this.findById(filtroPorId);

        if (entity.getFecBaja() != null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_EN_BAJA));

        if (entity.getFecInstalacion() != null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_INSTALADO));

        entity.setServicios(abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(filtroPorId)));
        entity.setPropagateMQ(abonado.getPropagateMQ());
        entity.setFecInstalacion(abonado.getFecInstalacion());
        entity.setFechaOperacion(new Date());

        this.modify(entity);
    }

    @Override
    public void desinstalar(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            AbonadosCCDTO original = getDao().getById(new AbonadosCCDTO(dto.getId()));

            if (original.getFecBaja() != null) {
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1004);
            }

            abonadosBIBusiness.desinstalar(new AbonadosBIDTO(dto.getId()));

            dto.setCodPassTokenSave(System.currentTimeMillis());
            getDao().desinstalarAbonado(dto);

            abonadoServicioCCBusiness.eliminarSuspensiones(new AbonadoServicioCCDTO(dto));

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto);
            logDTO.setClass(this.getClass());
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.DESINSTALAR.name());
            logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
            logCCBusiness.create(logDTO);
        } catch (GossanMapperException | SQLException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<String> obtenerAbonadosTelefonos(AbonadosCCDTO dto) throws BusinessException {
        try {
            return getDao().obtenerAbonadosTelefonos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Long obtenerCliente(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null)
            return null;
        try {
            return getDao().obtenerCodCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AbonadosCCDTO> findBasic(AbonadosCCDTO dto) throws BusinessException {
        try {
            if (dto.getLimiteQuery() == null)
                dto.setLimiteQuery(LIMIT_SUBSCRIBER);

            return getDao().findBasic(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AbonadosCCDTO> findByListId4OMV(List<Long> listId) throws RuleException, BusinessException {
        if (listId == null || listId.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OMV_SEARCH_ID_LIST_REQUIRED));
        }

        if (listId.size() > 20) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OMV_SEARCH_QUERY_MAX, "20"));
        }

        final List<Long> filterList = listId.stream().filter(id -> id != null && id.longValue() > 0).distinct().toList();
        if (filterList.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OMV_SEARCH_ID_LIST_REQUIRED));
        }

        try {
            return getDao().findByListId4OMV(filterList);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public AbonadosCCDTO findByIdWithServices(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        AbonadosCCDTO subscriber = this.findById(dto);
        subscriber.setServicios(abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(dto)));
        return subscriber;
    }

    @Override
    public void lockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));
        }
        if (dto.getLockStatus() == null || dto.getLockStatus().intValue() == AbonadoLockStatus.NO_LOCK.getValue()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "lockStatus"));
        }

        try {
            getDao().updateLockStatus(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        if (dto.getLockStatus() != null && dto.getLockStatus().intValue() == AbonadoLockStatus.NO_PAYMENT.getValue()) {
            abonadoServicioCCBusiness.eliminarSuspensionesVigenteYFuturas(new AbonadoServicioCCDTO(new AbonadosCCDTO(dto.getId())));
            AbonadoServicioCCDTO suspension = new AbonadoServicioCCDTO(dto);
            suspension.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
            abonadoServicioCCBusiness.altaSuspension(suspension);
        }

    }

    @Override
    public void unLockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));
        }

        try {
            AbonadosCCDTO abonadoId = new AbonadosCCDTO(dto.getId());
            AbonadosCCDTO entity = getDao().getMinimalById(abonadoId);

            if (entity.getLockStatus() != null && entity.getLockStatus().intValue() == AbonadoLockStatus.NO_PAYMENT.getValue()) {
                abonadoServicioCCBusiness.cerrarSuspension(new AbonadoServicioCCDTO(abonadoId));
            }

            entity.setLockStatus(AbonadoLockStatus.NO_LOCK.getValue());
            getDao().updateLockStatus(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void updateMigraManual(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            AbonadosCCDTO subscriberToLock = new AbonadosCCDTO(dto.getId());
            subscriberToLock.setLockStatus(AbonadoLockStatus.MIGRATING.getValue());
            subscriberToLock.setCodComercial(dto.getCodComercial());
            getDao().updateMigraManual(subscriberToLock);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void dismissSubscriber(AbonadosCCDTO subscriber) throws BusinessException, RuleException {

        try {
            Optional<DomainDTO> domain = obtenerDominio(subscriber);
            Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

            if (!service.isPresent())
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

            DismissLineService dismissLineService = service.get().createDismissLineService();
            if (dismissLineService != null)
                dismissLineService.cancelActiveLine(subscriber.getTxtTerminal());

        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    @Override
    public List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException("Faltan Datos");
        }
        try {
            return getDao().abonadosConPaquetesRelacinados(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadosCCDTO> findServiciosClientes(AbonadosCCDTO dto) throws BusinessException {
        try {
            List<AbonadosCCDTO> listAbonados = getDao().find(dto);

            for (AbonadosCCDTO abonadoLoop : listAbonados) {
                if (abonadoLoop.getCodProvision() != null) {
                    if (abonadoLoop.getCodProvision().equals(ProvisionEnum.GOLIX.getValue())) {
                        AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
                        abonadoGolix.setAbonado(abonadoLoop);
                        abonadoLoop.setAbonadoGolix(abonadoGolixCCBusiness.findById(abonadoGolix));
                    }

                    if (abonadoLoop.getCodProvision().equals(ProvisionEnum.GOLIX_VOIP.getValue())) {
                        AbonadoGolixVoipCCDTO abonadoGolixVoip = new AbonadoGolixVoipCCDTO();
                        abonadoGolixVoip.setAbonado(abonadoLoop);
                        abonadoLoop.setAbonadoGolixVoip(abonadoGolixVoipCCBusiness.findById(abonadoGolixVoip));
                    }
                }
            }

            return listAbonados;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public ICreateAteneaFactory getCreateAteneaFactory() {
        return createAteneaFactory;
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public IProvisionStatus getProvisionStatus() {
        return provisionStatus;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    @Override
    public Long countSubscriberByCustomer(AbonadosCCDTO abonado) throws BusinessException, ApiException {
        if (abonado == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (abonado.getCliente() == null || abonado.getCliente().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, CLIENTE_ID);

        try {
            return getDao().countSubscriberByCustomer(abonado);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public AbonadosCCDTO modify(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        if (abonado == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (abonado.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        return modifySync.execute(abonado.getId(), abonado, dto -> {
            AbonadosCCDTO original;

            if (dto.getServicios() == null)
                dto.setServicios(abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(new AbonadosCCDTO(dto.getId()))));

            try {
                original = getDao().getById(new AbonadosCCDTO(dto.getId()));
                original.setServicios(abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(new AbonadosCCDTO(original.getId()))));
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            return super.modify(dto, original);
        });
    }

    private boolean hayCambioPaquete(AbonadosCCDTO dto, AbonadosCCDTO original) {
        if (dto.getPaquete() == null && original.getPaquete() == null)
            return false;

        if (dto.getPaquete() == null && original.getPaquete() != null //
                || dto.getPaquete() != null && original.getPaquete() == null)
            return true;

        if (dto.getPaquete().getId() == null && original.getPaquete().getId() == null)
            return false;

        if (dto.getPaquete().getId() == null && original.getPaquete().getId() != null //
                || dto.getPaquete().getId() != null && original.getPaquete().getId() == null)
            return true;

        return !dto.getPaquete().getId().equals(original.getPaquete().getId());
    }

    /**
     * <p>
     * Compara el DTO pasado por parámetro con los datos existentenes en la BD. <br>
     * No se utiliza el DTO con el que se está trabajando ya que no siempre vienen todos los servicios.
     * </p>
     * 
     * @throws ApiException
     */
    private boolean hayCambioServicio(AbonadosCCDTO original) throws BusinessException, RuleException, ApiException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

        List<AbonadoServicioCCDTO> serviciosActuales = abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(new AbonadosCCDTO(original.getId())));

        if (serviciosActuales.size() != original.getServicios().size())
            return true;

        List<String> listServiciosActuales = new ArrayList<>();

        for (AbonadoServicioCCDTO abonadoServicio : serviciosActuales) {
            listServiciosActuales.add(abonadoServicio.getId().toString() + //
                    "#" + abonadoServicio.getServicio().getId().toString() + //
                    "#" + sdf.format(abonadoServicio.getFecDesde()) + //
                    "#" + (abonadoServicio.getFecHasta() == null ? "" : sdf.format(abonadoServicio.getFecHasta())));
        }

        List<String> listServicioOriginal = new ArrayList<>();

        for (AbonadoServicioCCDTO abonadoServicio : original.getServicios()) {
            listServicioOriginal.add(abonadoServicio.getId().toString() + //
                    "#" + abonadoServicio.getServicio().getId().toString() + //
                    "#" + sdf.format(abonadoServicio.getFecDesde()) + //
                    "#" + (abonadoServicio.getFecHasta() == null ? "" : sdf.format(abonadoServicio.getFecHasta())));
        }

        Collections.sort(listServiciosActuales);
        Collections.sort(listServicioOriginal);

        return !listServiciosActuales.equals(listServicioOriginal);
    }

    @Override
    public AbonadosCCDTO create(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        return createSync.execute(getTxtTerminal(abonado), abonado, super::create);
    }

    private String getTxtTerminal(AbonadosCCDTO abonado) throws ApiException {
        if (abonado == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(abonado.getTxtTerminal()))
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, TXT_TERMINAL);

        return abonado.getTxtTerminal();
    }

    @Override
    public List<AbonadosCCDTO> searchByCustomerAndTxtTerminal(AbonadosCCDTO abonado) throws BusinessException, ApiException {
        if (abonado == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (abonado.getCliente() == null || abonado.getCliente().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, CLIENTE_ID);

        if (StringUtils.isBlank(abonado.getTxtTerminal()))
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, TXT_TERMINAL);

        if (StringUtils.isBlank(abonado.getTxtAlias()))
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "txtAlias");

        if (StringUtils.isBlank(abonado.getTxtObservaciones()))
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "txtObservaciones");

        try {
            abonado.setLimiteQuery(IAbonadosCCBusiness.LIMIT_SEARCH_BY_CUSTOMER);
            return getDao().searchByCustomerAndTxtTerminal(abonado);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private boolean existe(AbonadosCCDTO dto) throws BusinessException {
        try {
            Long existe = getDao().existe(dto);
            return existe != null && existe > 0;
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Verifica que en el abonado vienen informados los servicios opcionales, si no es así se los asigna obteniéndolos de la BD<br>
     * Verifica que no hay solape de fechas<br>
     * Verifica que los servicios a asignar pertencen al paquete del abonado
     */
    private void validarAbonadoServicio(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if ((dto.getServicios() == null || dto.getServicios().isEmpty())
                && (dto.getServiciosBorrados() == null || dto.getServiciosBorrados().isEmpty())) {
            //
            // Si no se definidos las propiedas Servicios o ServiciosBorrados o están vacías, cargamos los servicios que tenga configurado el abonado.
            //
            if (dto.getId() != null) {
                dto.setServicios(abonadoServicioCCBusiness.obtenerTodosPorAbonado(new AbonadoServicioCCDTO(new AbonadosCCDTO(dto.getId()))));
            }
        } else {
            // Valido en este punto si los servicios son opcionales, ya que, solo quiero validar los servicios que nos envía.
            validarOpcionalAbonadoServicio(dto);

            //
            // Los abonados servicios de la BD tienen que estar en las propiedades Servicios o ServiciosBorrados
            //
            List<AbonadoServicioCCDTO> listAbonadoServicioBD = null;

            if (dto.getId() != null) {
                listAbonadoServicioBD = abonadoServicioCCBusiness.obtenerTodosPorAbonado(new AbonadoServicioCCDTO(new AbonadosCCDTO(dto.getId())));
            }

            if (listAbonadoServicioBD != null && !listAbonadoServicioBD.isEmpty()) {

                // Creo un mapa con los abonados servicios configurados que están la BD
                TreeMap<String, AbonadoServicioCCDTO> mapAbonadoServicioBD = new TreeMap<>();
                for (AbonadoServicioCCDTO abonadoServicioBDLoop : listAbonadoServicioBD) {
                    mapAbonadoServicioBD.put(abonadoServicioBDLoop.getId() + "-" + abonadoServicioBDLoop.getServicio().getId(),
                            abonadoServicioBDLoop);
                }

                // Elimino del map los servicios que ser quieren borrar
                if (dto.getServiciosBorrados() != null && !mapAbonadoServicioBD.isEmpty()) {
                    for (AbonadoServicioCCDTO abonadoServicioBorradoLoop : dto.getServiciosBorrados()) {
                        mapAbonadoServicioBD.remove(abonadoServicioBorradoLoop.getId() + "-" + abonadoServicioBorradoLoop.getServicio().getId());
                    }
                }

                // Elimino del map los servicios que ser quieren modificar
                if (dto.getServicios() != null && !mapAbonadoServicioBD.isEmpty()) {
                    for (AbonadoServicioCCDTO abonadoServicioLoop : dto.getServicios()) {
                        // Los nuevos servicios que se quieran añadir vendrá con id a null, esos no existen en el map
                        if (abonadoServicioLoop.getId() != null) {

                            if (!mapAbonadoServicioBD.containsKey(abonadoServicioLoop.getId() + "-" + abonadoServicioLoop.getServicio().getId())) {
                                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1003,
                                        abonadoServicioLoop.getServicio().getId().toString());
                            }

                            mapAbonadoServicioBD.remove(abonadoServicioLoop.getId() + "-" + abonadoServicioLoop.getServicio().getId());
                        }
                    }
                }

                // Si han quedado servicios en el map es porque no los han enviado, los añadimos a la lista de servicios
                if (!mapAbonadoServicioBD.isEmpty()) {
                    if (dto.getServicios() == null) {
                        dto.setServicios(new ArrayList<>());
                    }

                    for (Entry<String, AbonadoServicioCCDTO> entry : mapAbonadoServicioBD.entrySet()) {
                        dto.getServicios().add(entry.getValue());
                    }
                }
            }

            ordenarAbonadoServicios(dto.getServicios());

            validarSolapeAbonadoServicio(dto.getServicios());
        }
    }

    private void ordenarAbonadoServicios(List<AbonadoServicioCCDTO> listAbonadoServicio) {
        if (listAbonadoServicio != null && !listAbonadoServicio.isEmpty()) {
            listAbonadoServicio
                    .sort(Comparator.comparing((AbonadoServicioCCDTO a) -> a.getServicio().getId()).thenComparing(AbonadoServicioCCDTO::getFecDesde));
        }
    }

    private void validarSolapeAbonadoServicio(List<AbonadoServicioCCDTO> listAbonadoServicio) throws ApiException {
        if (listAbonadoServicio != null && !listAbonadoServicio.isEmpty()) {
            StringBuilder error = new StringBuilder();
            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE_TIME);

            for (int vIndex1 = 0; vIndex1 < listAbonadoServicio.size(); vIndex1++) {

                if (abonadoServicioValido(listAbonadoServicio.get(vIndex1))) {

                    for (int vIndex2 = vIndex1 + 1; vIndex2 < listAbonadoServicio.size(); vIndex2++) {

                        if (abonadoServicioValido(listAbonadoServicio.get(vIndex2))
                                && solapeAbonadoServicio(listAbonadoServicio.get(vIndex1), listAbonadoServicio.get(vIndex2))) {

                            error.append(String.format("%n%d [%s - %s] y [%s - %s]", //
                                    listAbonadoServicio.get(vIndex1).getServicio().getId(), //
                                    sdf.format(listAbonadoServicio.get(vIndex1).getFecDesde()), //
                                    listAbonadoServicio.get(vIndex1).getFecHasta() == null ? ""
                                            : sdf.format(listAbonadoServicio.get(vIndex1).getFecHasta()), //
                                    sdf.format(listAbonadoServicio.get(vIndex2).getFecDesde()), //
                                    listAbonadoServicio.get(vIndex2).getFecHasta() == null ? ""
                                            : sdf.format(listAbonadoServicio.get(vIndex2).getFecHasta())));
                        }
                    }
                }
            }

            if (!error.isEmpty()) {
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1006, error.toString());
            }
        }
    }

    private boolean abonadoServicioValido(AbonadoServicioCCDTO abonadoServicio) {
        if (abonadoServicio.getFecDesde() == null) {
            return false;
        }

        return !(abonadoServicio.getFecHasta() != null && abonadoServicio.getFecDesde().compareTo(abonadoServicio.getFecHasta()) >= 0);
    }

    private boolean solapeAbonadoServicio(AbonadoServicioCCDTO abonadoServicio1, AbonadoServicioCCDTO abonadoServicio2) {
        if (abonadoServicio1.getServicio().getId().equals(abonadoServicio2.getServicio().getId())) {
            return solapeRangoFechas(abonadoServicio1.getFecDesde(), abonadoServicio1.getFecHasta(), abonadoServicio2.getFecDesde(),
                    abonadoServicio2.getFecHasta());
        } else {
            return false;
        }
    }

    private boolean solapeRangoFechas(Date fecDesde1, Date fecHasta1, Date fecDesde2, Date fecHasta2) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(4000, 0, 1, 0, 0, 0);

        if (fecHasta1 == null) {
            fecHasta1 = calendar.getTime();
        }

        if (fecHasta2 == null) {
            fecHasta2 = calendar.getTime();
        }

        return !(fecHasta2.compareTo(fecDesde1) <= 0 || fecDesde2.compareTo(fecHasta1) >= 0);
    }

    private void instalarBIAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        AbonadosBIDTO abonadoBI = toAbonadoBI(dto, IndicadorActuacion.ALTA_ABONADO.getValue(), true);

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {

            AbonadosServicioBIDTO abonadoServicioBI = null;

            abonadoBI.setServicios(new ArrayList<>());

            for (AbonadoServicioCCDTO abonadoServicioCC : dto.getServicios()) {
                // Si la fecha hasta del servicio opcional es nula intentamos establecer una fecha por defecto.
                if (abonadoServicioCC.getFecHasta() == null) {
                    if (abonadoServicioCC.getAbonado() == null)
                        abonadoServicioCC.setAbonado(new AbonadosCCDTO(dto.getId()));

                    abonadoServicioCC.getAbonado().setFecInstalacion(dto.getFecInstalacion());
                    abonadoServicioCC.getAbonado().setPaquete(dto.getPaquete());
                    abonadoServicioCC.setFecHasta(abonadoServicioCCBusiness.getDefaultFecHasta(abonadoServicioCC));
                }

                if (abonadoServicioCC.getIndFacturable() != null && abonadoServicioCC.getIndFacturable().intValue() == 1) {
                    abonadoServicioBI = new AbonadosServicioBIDTO();
                    abonadoServicioBI.setCodAbonado(dto.getId());
                    abonadoServicioBI.setCodServicio(abonadoServicioCC.getServicio().getId());
                    abonadoServicioBI.setImpServicio(abonadoServicioCC.getImpPrecio());
                    abonadoServicioBI.setIndProrrate(abonadoServicioCC.getIndProrrateo());
                    abonadoServicioBI.setNumCiclosAplicarServicio(abonadoServicioCC.getNumCiclosAplicar());
                    abonadoServicioBI.setNumContadorDesc(abonadoServicioCC.getNumCiclosFact());
                    abonadoServicioBI.setNumContadorOrig(abonadoServicioCC.getNumCiclosFact());
                    abonadoServicioBI.setNumUnidades(abonadoServicioCC.getNumUnidades());
                    abonadoServicioBI.setIndTipoDescuento(abonadoServicioCC.getIndTipoDescuento());
                    abonadoServicioBI.setNumDescuento(abonadoServicioCC.getNumDescuento());
                    abonadoServicioBI.setTxtConcepto(abonadoServicioCC.getTxtConcepto());
                    abonadoServicioBI.setTxtDescuento(abonadoServicioCC.getTxtDescuento());

                    if (UtilsEnum.instance.compararFechas(abonadoServicioCC.getFecDesde(), dto.getFecInstalacion()) <= 0) {
                        abonadoServicioBI.setFecDesde(dto.getFecInstalacion());
                    } else {
                        abonadoServicioBI.setFecDesde(abonadoServicioCC.getFecDesde());
                    }
                    abonadoServicioBI.setFecHasta(abonadoServicioCC.getFecHasta());
                    abonadoBI.getServicios().add(abonadoServicioBI);
                }
            }
        }

        abonadosBIBusiness.create(abonadoBI);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.INSTALAR_ABONADO);
    }

    /**
     * Valida que los abonados servicios son opcionales en alguno de los paquetes asignados al abonado
     */
    private void validarOpcionalAbonadoServicio(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {

        if (abonado.getServicios() != null && !abonado.getServicios().isEmpty()) {
            List<Long> listServiciosOpcionales = new ArrayList<>(); // Lista con los servicios opcionales del paquete
            List<Long> listPaquetesFindPaqueteServicio = new ArrayList<>(); // Almacena los id de los paquetes de los que ya hemos obtenido los
                                                                            // servicios, la idea es no hacer más de una búsqueda por paquete.

            // Obtengo los servicios del paquete actual del abonado
            List<PaqueteServicioMKDTO> listPaqueteServicio = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(abonado.getPaquete()));

            if (listPaqueteServicio == null)
                listPaqueteServicio = new ArrayList<>();

            listPaquetesFindPaqueteServicio.add(abonado.getPaquete().getId());

            // Si estamos modificando, obtengo los servicios de los distintos paquetes que ha tenido el abonado mirando el histórico
            if (abonado.getId() != null) {
                List<AbonadosCCDTO> listHistoricoAbonado = obtenerHistoricoAbonado(abonado);

                for (AbonadosCCDTO historicoAbonadoLoop : listHistoricoAbonado) {

                    if (!listPaquetesFindPaqueteServicio.contains(historicoAbonadoLoop.getPaquete().getId())) {

                        List<PaqueteServicioMKDTO> listPaqueteServicioTemp = paqueteServicioMKBusiness
                                .find(new PaqueteServicioMKDTO(historicoAbonadoLoop.getPaquete()));

                        if (listPaqueteServicioTemp != null)
                            listPaqueteServicio.addAll(listPaqueteServicioTemp);

                        listPaquetesFindPaqueteServicio.add(historicoAbonadoLoop.getPaquete().getId());
                    }
                }
            }

            if (listPaqueteServicio != null && !listPaqueteServicio.isEmpty()) {
                for (PaqueteServicioMKDTO paqueteServicioLoop : listPaqueteServicio) {
                    if (paqueteServicioLoop.getbIndOpcional()) {
                        listServiciosOpcionales.add(paqueteServicioLoop.getServicio().getId());
                    }
                }
            } else {
                throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1001);
            }

            for (AbonadoServicioCCDTO abonadoServicioLoop : abonado.getServicios()) {
                if (abonadoServicioLoop.getId() == null && !listServiciosOpcionales.contains(abonadoServicioLoop.getServicio().getId())) {
                    throw new ApiException(ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS, ClassErrorEnum.ERROR_1002,
                            abonadoServicioLoop.getServicio().getId().toString());
                }
            }
        }
    }

    private void atributosDelete(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        if (abonado.getAtributosEliminar() != null && !abonado.getAtributosEliminar().isEmpty()) {

            for (AbonadoAtributoCCDTO abonadoAtributoLoop : abonado.getAtributosEliminar()) {
                abonadoAtributoLoop.setAbonado(new AbonadosCCDTO(abonado.getId()));
                abonadoAtributoCCBusiness.delete(abonadoAtributoLoop);
            }
        }
    }

    private void atributosPersistir(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        if (abonado.getAtributos() != null && !abonado.getAtributos().isEmpty()) {

            for (AbonadoAtributoCCDTO abonadoAtributoLoop : abonado.getAtributos()) {
                abonadoAtributoLoop.setAbonado(new AbonadosCCDTO(abonado.getId()));
                abonadoAtributoCCBusiness.persistir(abonadoAtributoLoop);
            }
        }
    }

    private boolean paramDescTarifCompatible() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESC_TARIF_COMPATIBLE);
        return param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(param.getValor().trim());
    }

    private void setUpForNew(AbonadosCCDTO dto) throws BusinessException {
        setUpCommon(dto);

        dto.setFecBaja(null); // En proceso de creación no es posible realizar la baja
    }

    private void setUpForUpdate(AbonadosCCDTO dto, AbonadosCCDTO entityOriginal) throws BusinessException {
        setUpCommon(dto);
    }

    private void setUpCommon(AbonadosCCDTO dto) throws BusinessException {
        if (paramDescTarifCompatible()) {
            if (dto.getDescuentosTarif() != null && !dto.getDescuentosTarif().isEmpty()) {
                dto.setDescuentoTarifario(dto.getDescuentosTarif().get(0).getDescuento());
            }
        } else {
            dto.setDescuentoTarifario(new PatDescuLlamMKRADTO());
        }
    }

    private Long abonadoConClienteBaja(AbonadosCCDTO dto) throws BusinessException {
        try {
            return getDao().abonadoConClienteBaja(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public void setAbonadosServicioBIBusiness(IAbonadosServicioBIBusiness abonadosServicioBIBusiness) {
        this.abonadosServicioBIBusiness = abonadosServicioBIBusiness;
    }

    public void setAbonadoConsumoMinimoCCBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        this.abonadoConsumoMinimoCCBusiness = abonadoConsumoMinimoCCBusiness;
    }

    public void setLuceneClientBusiness(ILuceneClientBusiness luceneClientBusiness) {
        this.luceneClientBusiness = luceneClientBusiness;
    }

    public void setAbonadosDescTarifCCBusiness(IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness) {
        this.abonadosDescTarifCCBusiness = abonadosDescTarifCCBusiness;
    }

    public void setLlamadaCableMovilRABusiness(ILlamadaCableMovilRABusiness llamadaCableMovilRABusiness) {
        this.llamadaCableMovilRABusiness = llamadaCableMovilRABusiness;
    }

    public void setAnomaliaRABusiness(IAnomaliaRABusiness anomaliaRABusiness) {
        this.anomaliaRABusiness = anomaliaRABusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }

    public void setAccionesProgramadasPRBusiness(IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness) {
        this.accionesProgramadasPRBusiness = accionesProgramadasPRBusiness;
    }

    public void setIvCTOAbonadoCCBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        this.ivCTOAbonadoCCBusiness = ivCTOAbonadoCCBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setAbonadosBIBusiness(IAbonadosBIBusiness abonadosBIBusiness) {
        this.abonadosBIBusiness = abonadosBIBusiness;
    }

    public void setAbonadoObsCCBusiness(IAbonadoObsCCBusiness abonadoObsCCBusiness) {
        this.abonadoObsCCBusiness = abonadoObsCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setOperacionesLogGEBusiness(IOperacionesLogGEBusiness operacionesLogGEBusiness) {
        this.operacionesLogGEBusiness = operacionesLogGEBusiness;
    }

    public void setPenalizacionAbonadoCCBusiness(IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness) {
        this.penalizacionAbonadoCCBusiness = penalizacionAbonadoCCBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setAbonadoGolixCCBusiness(IAbonadoGolixCCBusiness abonadoGolixCCBusiness) {
        this.abonadoGolixCCBusiness = abonadoGolixCCBusiness;
    }

    public void setAbonadoGolixVoipCCBusiness(IAbonadoGolixVoipCCBusiness abonadoGolixVoipCCBusiness) {
        this.abonadoGolixVoipCCBusiness = abonadoGolixVoipCCBusiness;
    }

    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public void setContextoAsignarValores(ContextoAsignarValores contextoAsignarValores) {
        this.contextoAsignarValores = contextoAsignarValores;
    }

    public void setContextoValidacion(ContextoValidacion contextoValidacion) {
        this.contextoValidacion = contextoValidacion;
    }

    public void setContextoAccion(ContextoAccion contextoAccion) {
        this.contextoAccion = contextoAccion;
    }
}
