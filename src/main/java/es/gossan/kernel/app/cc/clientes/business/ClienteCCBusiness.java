package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.dto.app.cc.clientes.TipoHerenciaClienteEnum;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ClientList;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IndicadorActuacion;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.kernel.app.ge.data.business.IOperacionesLogGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.ITipoCalleCCBusiness;
import es.gossan.kernel.app.it.avatel.atenea.GetUpdateCustomerRequest;
import es.gossan.kernel.app.it.avatel.atenea.ICreateAteneaFactory;
import es.gossan.kernel.app.it.intranet.business.IUserIntranetBusiness;
import es.gossan.kernel.app.pr.IProvisionStatus;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.st.personalizacion.validaciones.ContextoValidacion;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.ISystemConfig;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.lucene.business.IGosLuceneBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteCCBusiness extends AdapterBasicBusiness<ClienteCCDTO, ClienteCCMapper> implements IClienteCCBusiness {

    private static final long serialVersionUID = 7362407214554325098L;

    private static final Logger logger = LoggerFactory.getLogger(ClienteCCBusiness.class);

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El cliente no está en baja
         */
        ERROR_1001("1001", "El cliente no está en baja"), //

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

    private static final String ID = "id";

    private static final FSync<Long, ClienteCCDTO, ClienteCCDTO> modifySync = new FSync<>();

    private transient ContextoValidacion contextoValidacion;
    private transient ISystemConfig systemConfig;
    private transient IContextApp contextApp;
    private transient GosSecurity gosSecurity;
    private ILogCCBusiness logCCBusiness;
    private transient IProvisionStatus provisionStatus;
    private ICreateAteneaFactory createAteneaFactory;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private transient IGosLuceneBusiness gosLuceneBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private transient IUserIntranetBusiness userIntranetBusiness;
    private IMessageMQBusiness messageMQBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void createMessage(ClienteCCDTO dto, Long queue) throws BusinessException, RuleException, ApiException {

        if (dto.getDomain() != null) {
            messageMQBusiness.create(new MessageMQDTO(String.format("{\"%s\": %d, \"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId(),
                    ConstantesMQ.AttributesJSON.DOMAIN, dto.getDomain()), new QueueMQDTO(queue)));
        } else {
            messageMQBusiness.create(
                    new MessageMQDTO(String.format("{\"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId()), new QueueMQDTO(queue)));
        }
    }

    @Override
    protected void securityCreate(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityDelete(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);
        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityFindId(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityFindId(dto);
        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty() && dto != null && !gosSecurity.estaEnElDominio(dto.getDomain())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        checkBirthDateIsValid(dto.getFecNacimiento());

        if (dto.getCodSec() == null || dto.getCodSec().longValue() == 0) {
            if (Boolean.TRUE.equals(dto.getModoCodigoCliente())) {
                if (dto.getId() == null || dto.getId().longValue() < 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_OBLIGATORIO));
                }
            } else {

                Integer count = null;
                try {
                    count = getDao().existe(new ClienteCCDTO(dto.getId()));
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
                }
                if (count != null && count.intValue() > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_YA_EXISTE));
                }

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CC_CLIENTE_SECUENCE);

                if (param == null || StringUtils.isBlank(param.getValor())) {
                    try {
                        dto.setId(getDao().nextId());
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                    }
                } else {
                    try {
                        dto.setId(getDao().secuenceId());
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                    }
                }
            }
            dto.setCodSec(1l);
            dto.setCodTipcliente(0l);
            dto.setFecAlta(new Date());
            dto.setFecDesde(new Date());
            dto.setIndActuacion(0);// no se utiliza, da igual el valor
            dto.setIndAlta(0);

            if (dto.getIndFacturable() == null || dto.getIndFacturable().intValue() != 0) {
                dto.setIndFacturable(1);
            }

            if (dto.getCodTipcliente() == null || !Objects.equals(dto.getCodTipcliente(), TipoHerenciaClienteEnum.CON_HIJOS.getValue())) {
                dto.setCodTipcliente(TipoHerenciaClienteEnum.SIN_HIJOS.getValue());
            }

            if (dto.getDomain() != null) {
                if (!gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
                    GosUserDTO user = contextApp.getUser();
                    boolean encontrado = false;
                    for (DomainDTO d : user.getDominios()) {
                        if (d.getId().equals(dto.getDomain())) {
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_DOMINIO_OBLIGATORIO));
                    }
                }
            }

            if (dto.getDomain() == null) {
                GosUserDTO user = contextApp.getUser();
                if (user.getDominios() != null && !user.getDominios().isEmpty()) {
                    dto.setDomain(user.getDominios().get(0).getId());
                    for (DomainDTO d : user.getDominios()) {
                        if (d.getDf() != null && d.getDf().intValue() == 1) {
                            dto.setDomain(d.getId());
                            break;
                        }
                    }
                } else {
                    dto.setDomain(null);
                }
            }

        }

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        contextoValidacion.obtenerValidadorCliente().validar(dto);

        setUpCommon(dto);

        // Valido si el usuario web es válido para la intranet
        if (userIntranetBusiness.isActive() && StringUtils.isNoneBlank(dto.getTxtUsuarioWeb())
                && userIntranetBusiness.find(new UserIntranetDTO(dto.getTxtUsuarioWeb())) != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
        }

        userIntranetBusiness.checkForNew(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    private void setUpCommon(ClienteCCDTO dto) {
        dto.setTxtEmail(StringUtils.lowerCase(StringUtils.trim(dto.getTxtEmail())));
        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        dto.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        dto.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));
        dto.setCodPassTokenSave(System.currentTimeMillis());

        if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null) {
            dto.setNacionalidad(new PaisGEDTO(Constantes.Direcciones.PAIS_ESP));
        }

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
            }
        }
    }

    private void checkBirthDateIsValid(Date birthDate) throws RuleException {
        if (birthDate != null) {
            Calendar birthDateLimit = Calendar.getInstance();
            birthDateLimit.set(1900, 1, 1);
            if (birthDate.compareTo(birthDateLimit.getTime()) < 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_BIRTH_DATE));
        }
    }

    @Override
    protected void afterCreate(ClienteCCDTO dto, ClienteCCDTO created) throws RuleException, BusinessException, ApiException {

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
                item.setCliente(new ClienteCCDTO(created.getId()));
                direccionClienteCCBusiness.create(item);
            }
        }

        atributosPersistir(created);

        if (dto.getCodClienteP() != null) {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(dto.getCodClienteP());
            cliente.setCodTipcliente(TipoHerenciaClienteEnum.CON_HIJOS.getValue());
            try {
                getDao().updateSubnivel(cliente);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }

        createBICliente(dto);

        if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.GRANOLLERS.name())
                || StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ESTABANELL.name())) {
            // En Granolles si la forma de pago del cliente es domiciliación, la referencia de la remesa se crea en la creación/edición del cliente y
            // no en el momento de la facturación
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.create(rrco);
            }
        }

        if (dto.getAlarmas() != null) {
            for (AlarmasRADTO a : dto.getAlarmas()) {
                a.setCliente(new ClienteCCDTO(created.getId()));
                alarmasRABusiness.create(a);
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClass(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarCliente(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.CREAR_CLIENTE);

        // Creo el usuario en la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        userIntranetBusiness.create(new UserIntranetDTO(created.getTxtUsuarioWeb()));
    }

    private void createBICliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        // cliente
        ClientesBIDTO bicliente = toBIDTO(dto);
        try {
            List<PeriodosBIDTO> list = null;
            list = getDao().obtenerPeriodoCliente(dto);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }

            clientesBIBusiness.create(bicliente);

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(Calendar.MONTH, +1);

            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setCodCliente(dto.getCodCliente());
            filtro.setFecDesde(gc.getTime());
            filtro.setFecHasta(null);

            filtro.setCiclo(new CiclosBIDTO(dto.getCiclo().getId()));

            list = getDao().obtenerPeriodoCliente(filtro);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }
            clientesBIBusiness.create(bicliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private ClientesBIDTO toBIDTO(final ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        Long vNumDiasVenc;

        ClientesBIDTO cliBI = new ClientesBIDTO();
        cliBI.setCodCliente(dto.getId());
        cliBI.setAgrupacion(dto.getAgrupacion());
        cliBI.setCatCliente(dto.getCatCliente());
        cliBI.setCatImpositiva(dto.getCatImpositiva());
        cliBI.setCodClienteP(dto.getCodClienteP());
        cliBI.setCodTipcliente(dto.getCodTipcliente());
        cliBI.setNumSerie(dto.getNumSerie());

        cliBI.setCiclo(dto.getCiclo());

        cliBI.setGrpImpresion(dto.getGrpImpresion());
        cliBI.setTipoImpresion(dto.getTipoImpresion());

        cliBI.setFormapago(dto.getFormapago());
        cliBI.setTxtNumformatopago(dto.getTxtNumformatopago());
        cliBI.setIndActuacion(IndicadorActuacion.ALTA_CLIENTE.getValue());
        cliBI.setIndAlta(StringUtils.isBlank(dto.getTxtTitular()) ? 0 : 2);
        cliBI.setIndFacturable(dto.getIndFacturable());
        cliBI.setIndFacturado(0l);

        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NUM_DIASVENC_LIBRE) != null) {
            try {
                vNumDiasVenc = Long.parseLong(dto.getNumDiasvenc());
            } catch (java.lang.NumberFormatException e) {
                vNumDiasVenc = 1l;
            }

            if (vNumDiasVenc < 0) {
                vNumDiasVenc = -1l;
            } else if (vNumDiasVenc == 0) {
                vNumDiasVenc = 1l;
            }

            cliBI.setNumDiasvenc(vNumDiasVenc);
        } else {
            if (StringUtils.equalsIgnoreCase(dto.getNumDiasvenc(), "-1")) {
                cliBI.setNumDiasvenc(-1l);
            } else {
                cliBI.setNumDiasvenc(1l);
            }
        }

        if (dto.getDireccion() == null) {
            Optional<DireccionClienteCCDTO> direccionFacturacionCliente = dto.getDirecciones().stream().filter(direccionCliente -> direccionCliente
                    .getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()).findFirst();

            if (direccionFacturacionCliente.isPresent()) {
                dto.setDireccion(direccionFacturacionCliente.get().getDireccion());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Cliente sin dirección de facturación");
            }
        }

        cliBI.setCodPostal(dto.getDireccion().getCodPostal());
        cliBI.setLocalidad(dto.getDireccion().getLocalidad());
        // ojo tipo calle no tiene xq venir actualizadooo buscar en bbdd y listo.
        dto.getDireccion().setTipoCalle(tipoCalleCCBusiness.findById(dto.getDireccion().getTipoCalle()));

        cliBI.setTxtCalle(StringUtils.trim(
                DireccionFormatter.generarCalle(dto.getDireccion(), utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE))));

        cliBI.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        cliBI.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        cliBI.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        cliBI.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

        return cliBI;
    }

    @Override
    public ClienteCCDTO modify(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (cliente.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        return modifySync.execute(cliente.getId(), cliente, dto -> {
            ClienteCCDTO original;

            try {
                original = getDao().getById(new ClienteCCDTO(dto.getId()));
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            return super.modify(dto, original);
        });
    }

    @Override
    protected void beforeModify(ClienteCCDTO dto, ClienteCCDTO original) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, original);

        checkBirthDateIsValid(dto.getFecNacimiento());

        if (original.getCodPassToken() != null && !original.getCodPassToken().equals(dto.getCodPassToken())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD));
        }

        if (!UtilsEnum.instance.equalsObject(original.getDomain(), dto.getDomain())
                && !gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (!UtilsEnum.instance.equalsObject(original.getIndFacturable(), dto.getIndFacturable())
                && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE_FACTURABLE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        contextoValidacion.obtenerValidadorCliente().validar(dto);

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
            }
        }

        setUpCommon(dto);

        if (dto.getCodTipcliente() == null || dto.getCodTipcliente().longValue() < 0)
            dto.setCodTipcliente(original.getCodTipcliente());

        // Chema indica que no se permite editar el ciclo de un cliente, para modificarlo tienen que solicitarlo a soporte.
        dto.setCiclo(original.getCiclo());

        /*
         * Si hay cargos pendiente de cobro asociado al cliente actualizamoos el txtNumformaPago de cartega con el txtNumformaPago del cliente.
         * 
         * En be-gossan se hace en el afterModify
         */
        if (dto.getFormapago() != null //
                && dto.getFormapago().getCodN19() != null //
                && dto.getFormapago().getCodN19().getValue() > 0 //
                && original.getFormapago() != null //
                && original.getFormapago().getCodN19() != null //
                && StringUtils.isNoneBlank(dto.getTxtNumformatopago()) //
                && StringUtils.isNotBlank(original.getTxtNumformatopago()) //
                && (!dto.getFormapago().getId().equals(original.getFormapago().getId())
                        || !dto.getTxtNumformatopago().equalsIgnoreCase(original.getTxtNumformatopago()))) {

            CarteraCODTO cartera = null;

            cartera = new CarteraCODTO();
            cartera.setCodCliente(original.getId());
            cartera.setIndFormapago(original.getFormapago().getId());
            cartera.setTxtNumformatopago(original.getTxtNumformatopago());

            carteraCOBusiness.changeFormaPago(new CarteraUpdatePayInfoDTO(cartera, dto.getFormapago()));
            carteraCOBusiness.changeIBAN(new CarteraUpdatePayInfoDTO(cartera, dto.getTxtNumformatopago()));
        }

        // Valido si el usuario web es válido para la intranet
        if (userIntranetBusiness.isActive() //
                && !StringUtils.equals(original.getTxtUsuarioWeb(), dto.getTxtUsuarioWeb()) //
                && StringUtils.isNotBlank(dto.getTxtUsuarioWeb()) //
                && userIntranetBusiness.find(new UserIntranetDTO(dto.getTxtUsuarioWeb())) != null) {

            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
        }

        userIntranetBusiness.checkForUpdate(new UserIntranetDTO(original.getTxtUsuarioWeb()), new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    @Override
    protected ClienteCCDTO doModify(ClienteCCDTO dto, ClienteCCDTO clienteOriginal) throws BusinessInternalException {

        dto.setUpdated(Boolean.FALSE);

        if (!clienteOriginal.equals(dto)) {
            if (clienteOriginal.getFecBaja() != null) {
                super.doModify(dto);
                clientesBIBusiness.modify(toBIDTO(dto));
            } else {
                clienteOriginal.setFecHasta(new Date());
                super.doModify(clienteOriginal);

                dto.setFecAlta(clienteOriginal.getFecAlta());
                dto.setFecDesde(new Date());
                dto.setFecHasta(null);
                dto.setCodSec(null);
                dto = super.doCreate(dto);

                // ojo con las fechas
                clientesBIBusiness.modify(toBIDTO(dto));

                dto.setUpdated(Boolean.TRUE);
            }
        } else {
            clientesBIBusiness.updateDir(toBIDTO(dto));
        }
        return dto;
    }

    @Override
    protected void afterModify(ClienteCCDTO dto, ClienteCCDTO clienteOriginal) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto, clienteOriginal);

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getId() == null || item.getDireccion().getId().longValue() == 0l) {
                    item.setCliente(new ClienteCCDTO(dto.getId()));
                    direccionClienteCCBusiness.create(item);
                } else {
                    if (item.isBorrar()) {
                        if (item.getDireccion() == null || item.getDireccion().getTipoDireccion() == null
                                || item.getDireccion().getTipoDireccion().getId() == null
                                || item.getDireccion().getTipoDireccion().getId().longValue() == 0l) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                    new Exception("Faltan datos de la dirección para poder eliminar el registro."));
                        } else {
                            if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DIR_ERASABLE));
                            } else {
                                direccionClienteCCBusiness.delete(item);
                            }
                        }
                    } else {
                        direccionClienteCCBusiness.modify(item);
                    }
                }
            }
        }

        atributosPersistir(dto);

        atributosDelete(dto);

        cambiociclocliente(dto);

        if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.GRANOLLERS.name())
                || StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ESTABANELL.name())) {
            // En Granolles si la forma de pago del cliente es domiciliación, la referencia de la remesa se crea en la creación/edición del cliente y
            // no en el momento de la facturación
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco = referenciasRemesaCOBusiness.findById(rrco);
                if (rrco == null) {
                    rrco = new ReferenciasRemesaCODTO();
                    rrco.setCodCliente(dto.getId());
                    rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                    referenciasRemesaCOBusiness.create(rrco);
                } else {
                    if (!StringUtils.equalsIgnoreCase(dto.getTxtNumformatopago().trim(), rrco.getTxtCtaAct().trim())) {
                        rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                        referenciasRemesaCOBusiness.actualizarCuenta(rrco);
                    }
                }
            }
        }

        /*
         * Si hay cargos pendiente de cobro asociado al cliente actualizamoos el txtNumformaPago de cartega con el txtNumformaPago del cliente.
         * 
         * En gosbilling se hace en el beforeModify
         */
        if (dto.getFormapago() != null //
                && dto.getFormapago().getCodN19() != null //
                && dto.getFormapago().getCodN19().getValue() > 0 //
                && clienteOriginal.getFormapago() != null //
                && clienteOriginal.getFormapago().getCodN19() != null //
                && StringUtils.isNoneBlank(dto.getTxtNumformatopago()) //
                && StringUtils.isNotBlank(clienteOriginal.getTxtNumformatopago()) //
                && (!dto.getFormapago().getId().equals(clienteOriginal.getFormapago().getId())
                        || !dto.getTxtNumformatopago().equalsIgnoreCase(clienteOriginal.getTxtNumformatopago()))) {

            CarteraCODTO cartera = null;

            cartera = new CarteraCODTO();
            cartera.setCodCliente(clienteOriginal.getId());
            cartera.setIndFormapago(clienteOriginal.getFormapago().getId());
            cartera.setTxtNumformatopago(clienteOriginal.getTxtNumformatopago());

            carteraCOBusiness.changeFormaPago(new CarteraUpdatePayInfoDTO(cartera, dto.getFormapago()));
            carteraCOBusiness.changeIBAN(new CarteraUpdatePayInfoDTO(cartera, dto.getTxtNumformatopago()));
        }

        if (Boolean.TRUE.equals(dto.getUpdated()) && provisionStatus.isActive(ProvisionEnum.ATENEA) && esClienteAtenea(dto)
                && estanModificadosDatosAtenea(dto)) {

            comprobarAbobadosAteneaSinInstalar(dto);

            try {
                Optional<AteneaServiceFactory> ateneafactory = createAteneaFactory.getInstance(Optional.of(new DomainDTO(dto.getDomain())));
                if (!ateneafactory.isPresent())
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
                ateneafactory.get().createCustomerService().updateCustomer(GetUpdateCustomerRequest.from.customer(dto));
            } catch (AteneaDataException adex) {
                throw new RuleException(adex.getMessage());
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClass(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarClienteModificado(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.EDITAR_CLIENTE);

        // Creo, modifico o elimino el usuario en la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        if (userIntranetBusiness.isActive()) {
            try {
                if (StringUtils.isNotBlank(clienteOriginal.getTxtUsuarioWeb()) && StringUtils.isNotBlank(dto.getTxtUsuarioWeb())) {
                    userIntranetBusiness.modify(new UserIntranetDTO(clienteOriginal.getTxtUsuarioWeb()), new UserIntranetDTO(dto.getTxtUsuarioWeb()));
                } else {
                    if (StringUtils.isNotBlank(clienteOriginal.getTxtUsuarioWeb())) {
                        userIntranetBusiness.delete(new UserIntranetDTO(clienteOriginal.getTxtUsuarioWeb()));
                    }
                    if (StringUtils.isNotBlank(dto.getTxtUsuarioWeb())) {
                        userIntranetBusiness.create(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    public boolean esClienteAtenea(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos del cliente");
        }

        try {
            return getDao().tieneAbonadosAtenea(new ClienteCCDTO(dto.getId())) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void comprobarAbobadosAteneaSinInstalar(ClienteCCDTO dto) throws BusinessException, RuleException {

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos del cliente");
        }

        List<String> listTxtTerminal = null;
        try {
            listTxtTerminal = getDao().tieneAbonadosAteneaSinInstalar(new ClienteCCDTO(dto.getId()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        if (listTxtTerminal != null && !listTxtTerminal.isEmpty()) {
            StringBuilder sbuild = new StringBuilder();
            for (String terminal : listTxtTerminal) {
                sbuild.append(",").append(terminal);
            }
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_ATENEA_ABONADO_SIN_INSTALAR, sbuild.substring(1)));
        }
    }

    private boolean estanModificadosDatosAtenea(ClienteCCDTO dto) throws BusinessException {
        try {
            ClienteCCDTO entity = getDao().versionAnteriorCliente(new ClienteCCDTO(dto.getId()));
            return !StringUtils.equals(dto.getTxtNombre(), entity.getTxtNombre()) //
                    || !StringUtils.equals(dto.getTxtApellido(), entity.getTxtApellido()) //
                    || !StringUtils.equals(dto.getTxtLastApellido(), entity.getTxtLastApellido()) //
                    || !StringUtils.equals(dto.getTxtIndfiscal(), entity.getTxtIndfiscal()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getNacionalidad(), entity.getNacionalidad()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getTipoIdentificador(), entity.getTipoIdentificador()); //
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterFindById(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null && dto.getId() != null) {
            dto.setDirecciones(direccionClienteCCBusiness.find(new DireccionClienteCCDTO(dto, null)));
            dto.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO().setClienteObject(dto)));
        }
    }

    @Override
    protected void afterFind(List<ClienteCCDTO> list, ClienteCCDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        if (dto.isRecuperarAtributos() || dto.isRecuperarPaquete()) {
            for (ClienteCCDTO c : list) {
                if (dto.isRecuperarAtributos())
                    c.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO().setClienteObject(c)));
                if (dto.isRecuperarPaquete())
                    c.setAbonados(obtenerAbonadosPaquetesBuscador(c));
            }
        }
    }

    @Override
    protected ClienteCCDTO beforeFind(ClienteCCDTO dto) throws RuleException, BusinessException {
        GosUserDTO gu = contextApp.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            dto.setListadoDominio(gu.getDominios());
        }

        return dto;
    }

    @Override
    protected void afterDelete(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logDTO.setClass(ClienteCCBusiness.class);
        logCCBusiness.create(logDTO);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_CLIENTE);

        // Elimino el usuario de la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        userIntranetBusiness.delete(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    @Override
    public Long siguienteCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(contextApp.getUser().getDominios());

            return getDao().siguienteCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long anteriorCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(contextApp.getUser().getDominios());

            return getDao().anteriorCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<ClienteCCDTO> obtenerHistoricoCliente(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> list = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            list = getDao().obtenerHistoricoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return list;
    }

    @Override
    public List<ClienteCCDTO> obtenerJerarquiaTotal(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> padres = null;
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            padres = getDao().obtenerPadres(dto);
            hijos = getDao().obtenerHijos(dto);
            if (hijos != null && !hijos.isEmpty()) {
                hijos.remove(0); // borramos el primer nodo que será el propio nodo seleccionado, ya lo tenemos en padres
                if (padres != null) {
                    padres.addAll(hijos);
                } else {
                    padres = hijos;
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return padres;
    }

    @Override
    public List<ClienteCCDTO> obtenerHijos(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            hijos = getDao().obtenerHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return hijos;
    }

    @Override
    protected void beforeDelete(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getId() == null || dto.getId().intValue() < 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        Long total = 1l;
        try {
            total = getDao().comprobarLlamadasAntesDeBorrar(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (total != null && total.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ELIMINAR_CLIENTE_LLAMADAS));
        }
        // limpiamos de bbdd todas las relaciones
        try {
            getDao().deleteIncidenciasPasos(dto);
            getDao().deleteIncidencias(dto);

            getDao().deleteBIAbonadoServicio(dto);
            getDao().deleteBIAbonado(dto);
            getDao().deleteCargos(dto);
            getDao().deleteAbonos(dto);
            getDao().deleteClientesDelegados(dto);
            getDao().deleteClientesDescuentos(dto);
            getDao().deleteFactura(dto);
            getDao().deleteFacturaSimulacion(dto);

            getDao().deleteBIClientes(dto);
            getDao().deleteAbonadoArticulo(dto);
            getDao().deleteAbonadoOBS(dto);
            getDao().deleteAbonadoServicio(dto);
            getDao().deleteAbonadoDescTarif(dto);
            getDao().deleteAbonadoConsumoMinimo(dto);
            getDao().updateStocksAtributos4Del(dto);
            getDao().deleteAbonado(dto);

            getDao().deleteDireccion(dto);
            getDao().deleteDireccionCliente(dto);
            getDao().deleteClienteAtributo(dto);

            getDao().deleteCartera(dto);
            getDao().deleteCancelado(dto);
            getDao().deleteIntroCartera(dto);

            getDao().deleteOrdenLista(dto);
            getDao().deleteOrdenes(dto);

            getDao().deleteRefRemesa(dto);

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void bajaLogicaCliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.BAJA_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        try {

            dto.setFecBaja(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setCodPassTokenSave(System.currentTimeMillis());
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreBajaLogica(dto);
            }
            getDao().updateBajaLogica(dto);

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClass(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.BAJA_LOGICA.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.BAJA_CLIENTE);
    }

    /**
     * Rehabilitar abonado pasa previamente por la pantalla en gosbilling para validar los datos. Por eso necesitamos utilizar los datos del DTO y
     * además para comprobar si el usuario puede ser rehabilitado. Los datos ya estarían validados si hemos pasadom por la pantalla, si estamos usando
     * la API vienen de base de datos y tambiñen deberñian ser vñalidos
     */
    @Override
    public void rehabilitarClienteEnBaja(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.REHABILITAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        ClienteCCDTO dtoBD = findById(new ClienteCCDTO(dto.getId()));

        if (dtoBD == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0004, ID);

        if (dtoBD.getFecBaja() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, ClassErrorEnum.ERROR_1001);

        try {
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreRehabilitar(dto);
            }

            dto.setFecBaja(null);
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(null);
            dto.setCodSec(dto.getCodSec() + 1); // el insert ya lo calcula, actualizamos el objeto para que esté sinc con la bbdd.
            dto.setCodPassTokenSave(System.currentTimeMillis());

            getDao().save(dto);
            clientesBIBusiness.modify(toBIDTO(dto));

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClass(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.REHABILITAR.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.REHABILITAR_CLIENTE);
    }

    @Override
    public List<ClienteCCDTO> threadFind(ClienteCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        try {
            return this.doFind(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Boolean nombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtNombre()) || StringUtils.isBlank(dto.getTxtApellido())
                || StringUtils.isBlank(dto.getTxtLastApellido())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            Long count = getDao().nombreUnico(dto);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean validarCodigo(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null || dto.getId().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_COD_NO_VALIDO));
        }

        Integer total = null;
        try {
            total = getDao().existe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al comprobar si existe el cliente");
        }

        return total == null || total.intValue() == 0;
    }

    private void cambiociclocliente(ClienteCCDTO cliente) throws BusinessException {
        try {
            if (cliente.isCicloModificado()) {
                getDao().updateCambioCicloCCAbonado(cliente);
                getDao().updateCambioCicloBIAbonado(cliente);
                getDao().updateCambioCicloRAAcumulado(cliente);
                getDao().updateCambioCicloRALlamada(cliente);
                getDao().updateCambioCicloBICargos(cliente);
                getDao().updateCambioCicloCCCliente(cliente);
                getDao().updateCambioCicloBICliente(cliente);
                getDao().updateCambioCicloRAAlarmas(cliente);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<Long> buscarNombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNombre())) {
            try {
                return getDao().buscarNombreUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> buscarTelefono1Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf1())) {
            try {
                return getDao().buscarTelefono1Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> buscarTelefono2Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf2())) {
            try {
                return getDao().buscarTelefono2Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> buscarDNIUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtIndfiscal())) {
            try {
                return getDao().buscarDNIUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> buscarCCCUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            try {
                return getDao().buscarCCCUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> buscarMAILUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtEmail())) {
            try {
                return getDao().buscarMAILUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public void eliminarReferenciasSEPA(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().eliminarReferenciasSEPA(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

    }

    @Override
    public List<ClienteCCDTO> obtenerClientesHijos(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodClienteP() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerClientesHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

    }

    @Override
    public void comprobarDominio(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        GosUserDTO user = contextApp.getUser();
        if (user.getDominiosMap() != null && !user.getDominiosMap().isEmpty()) {
            Long domain = null;
            try {
                domain = getDao().comprobarDominio(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            if (domain == null || !user.getDominiosMap().containsKey(domain))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    public boolean perteneceAUnaJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            Long count = getDao().perteneceAUnaJerarquia(cliente);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deshacerJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().deshacerJerarquiaNodo(cliente);
            getDao().deshacerJerarquiaHijos(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<ClienteCCDTO> existeClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }
        try {
            return getDao().existeClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<ClienteCCDTO> existeDireccionClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }
        try {
            return getDao().existeDireccionClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void altaClientePotencial(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        List<ClienteAtributoCCDTO> vClienteAtributos;

        ParamGSDTO param = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_CLIENTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatCliente(new CATClienteDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_GRP_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setGrpImpresion(new GRPImpresionDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_FORMA_PAGO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setFormapago(new FormaPagoCODTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPOSTIVA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatImpositiva(new CatImpositivaBIDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setTipoImpresion(new TipoImpresionGEDTO(Long.parseLong(param.getValor()), null));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CICLO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCiclo(new CiclosBIDTO(Long.parseLong(param.getValor())));
        }

        dto.setCodTipcliente(TipoHerenciaClienteEnum.SIN_HIJOS.getValue());
        dto.setNumDiasvenc("1");
        dto.setFecAlta(new Date());
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));

        dto.setIndFacturable(1);

        dto.setDirecciones(new ArrayList<>());
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValue(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setDireccion(SerializationUtils.clone(dto.getDireccion()));
        dto.getDireccion().setId(null);
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValue(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setCodSec(null);
        /*
         * Establezco el atríbuto para indicar que es un cliente potencial
         */
        vClienteAtributos = new ArrayList<>();
        vClienteAtributos.add(
                new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.Atributos.Cliente.CLIENTE_POTENCIAL, (long) 1, "Si", null));
        vClienteAtributos
                .add(new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.Atributos.Cliente.COMERCIAL, (long) 1, "", null));

        dto.setAtributos(vClienteAtributos);

        create(dto);
    }

    @Override
    public ClienteCCDTO clienteBasicoPorID(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        try {

            return getDao().clienteBasicoPorID(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Boolean clienteConPaqueteSeleccionado(ClienteCCDTO dto) throws BusinessException {
        Long count = null;
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        try {

            count = getDao().clienteConPaqueteSeleccionado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return count != null && count.longValue() > 0;
    }

    /**
     * @deprecated Use {@link ClienteCCBusiness#findLocale(ClienteCCDTO)}
     */
    @Deprecated(since = "2024-04-12", forRemoval = true)
    @Override
    public String obtenerLocale(ClienteCCDTO cliente) {
        Locale locale = findLocale(cliente, null);

        return locale == null ? "" : "_" + locale.toString();
    }

    @Override
    public Locale findLocale(ClienteCCDTO cliente) {
        return findLocale(cliente, null);
    }

    @Override
    public Locale findLocale(ClienteCCDTO cliente, Locale localeDefault) {
        try {
            ParamGSDTO vParam = null;
            String[] vLanguageCountry = null;
            ClienteAtributoCCDTO vClienteAtributo = null;
            List<ClienteAtributoCCDTO> vClienteAtributos = null;

            if (cliente != null) {
                vClienteAtributo = new ClienteAtributoCCDTO();
                vClienteAtributo.setCliente(cliente);
                vClienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.Cliente.LOCALE));
                vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

                if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                    vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getValue(), "_");
                } else {
                    vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                    if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                        vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                    }
                }
            }

            if (vLanguageCountry != null && vLanguageCountry.length == 2) {
                return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return localeDefault;
    }

    @Override
    public List<AbonadosCCDTO> obtenerAbonadosPaquetesBuscador(ClienteCCDTO cliente) throws BusinessException {
        List<AbonadosCCDTO> abonados = new ArrayList<>();
        try {
            List<String> paquetes = getDao().obtenerAbonadosPaquetesBuscador(cliente);
            if (paquetes != null) {
                AbonadosCCDTO ab = null;
                for (String p : paquetes) {
                    ab = new AbonadosCCDTO();
                    ab.setPaquete(new PaquetesMKDTO());
                    ab.getPaquete().setName(p);
                    abonados.add(ab);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return abonados;
    }

    @Override
    public ClienteCCDTO obtenerClienteMail(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerClienteMail(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long obtenerCategoriaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerCategoriaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long obtenerZonaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerZonaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<ClienteCCDTO> buscarClienteIPD(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || StringUtils.isBlank(cliente.getTxtIndfiscal()))
            return Collections.emptyList();
        try {
            return getDao().buscarClienteIPD(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean esClientePotencial(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {

        if (cliente == null || cliente.getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));

        List<ClienteAtributoCCDTO> atributos = clienteAtributoCCBusiness
                .find(new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.Cliente.CLIENTE_POTENCIAL)));

        if (atributos != null && !atributos.isEmpty()) {

            ClienteAtributoCCDTO atributoClientePotencial = atributos.get(0);

            for (String afirmacion : Constantes.Values.CONFIRMACION_POSITIVA) {
                if (StringUtils.equalsIgnoreCase(afirmacion, atributoClientePotencial.getValue()))
                    return true;
            }
        }
        return false;
    }

    @Override
    public List<ClienteCCDTO> findBasic(ClienteCCDTO cliente) throws BusinessException {
        GosUserDTO gu = contextApp.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            cliente.setListadoDominio(gu.getDominios());
        }

        try {
            return getDao().findBasic(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Optional<DomainDTO> obtenerDominio(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            Long domainId = getDao().obtenerDominio(cliente);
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

    @Override
    public Long minCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            GosUserDTO gu = contextApp.getUser();
            if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
                cliente.setListadoDominio(gu.getDominios());
            }

            return getDao().minCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long maxCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            GosUserDTO gu = contextApp.getUser();
            if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
                cliente.setListadoDominio(gu.getDominios());
            }

            return getDao().maxCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void atributosDelete(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente.getAtributosEliminar() != null && !cliente.getAtributosEliminar().isEmpty()) {

            for (ClienteAtributoCCDTO clienteAtributoLoop : cliente.getAtributosEliminar()) {
                clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                clienteAtributoCCBusiness.delete(clienteAtributoLoop);
            }
        }
    }

    private void atributosPersistir(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {

            for (ClienteAtributoCCDTO clienteAtributoLoop : cliente.getAtributos()) {
                clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                clienteAtributoCCBusiness.persistir(clienteAtributoLoop);
            }
        }
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    public void setOperacionesLogGEBusiness(IOperacionesLogGEBusiness operacionesLogGEBusiness) {
        this.operacionesLogGEBusiness = operacionesLogGEBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setUserIntranetBusiness(IUserIntranetBusiness userIntranetBusiness) {
        this.userIntranetBusiness = userIntranetBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setContextoValidacion(ContextoValidacion contextoValidacion) {
        this.contextoValidacion = contextoValidacion;
    }
}
