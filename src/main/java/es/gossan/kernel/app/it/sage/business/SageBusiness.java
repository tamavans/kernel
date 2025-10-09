package es.gossan.kernel.app.it.sage.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.app.ge.data.business.IBancosGEBusiness;
import es.gossan.kernel.app.pr.IProvisionStatus;
import es.gossan.kernel.core.ISystemConfig;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.sage.GSContext;
import es.gossan.sage.GSContextImpl;
import es.gossan.sage.dto.ImpagoDTO;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.sage.dto.SMandatoDTO;
import es.gossan.sage.exceptions.GSBusinessException;
import es.gossan.sage.exceptions.GSRuleException;
import es.gossan.sage.impago.ConsultaImpagoAPIImpl;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SageBusiness implements ISageBusiness {

    private static final Logger logger = LoggerFactory.getLogger(SageBusiness.class);

    private final IClienteCCBusiness clienteCCBusiness;
    private final IFormasPagoCOBusiness formasPagoCOBusiness;
    private final IBancosGEBusiness bancosGEBusiness;
    private final IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private final IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private final IParamGSBusiness paramGSBusiness;
    private final ILogCCBusiness logCCBusiness;
    private final IProvisionStatus prosionStatus;
    private final ISystemConfig systemConfig;

    @Autowired
    public SageBusiness(//
            IClienteCCBusiness clienteCCBusiness, //
            IFormasPagoCOBusiness formasPagoCOBusiness, //
            IBancosGEBusiness bancosGEBusiness, //
            IClienteAtributoCCBusiness clienteAtributoCCBusiness, //
            IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness, //
            IParamGSBusiness paramGSBusiness, //
            ILogCCBusiness logCCBusiness, //
            IProvisionStatus prosionStatus, //
            ISystemConfig systemConfig //
    ) {
        super();

        this.clienteCCBusiness = clienteCCBusiness;
        this.formasPagoCOBusiness = formasPagoCOBusiness;
        this.bancosGEBusiness = bancosGEBusiness;
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
        this.paramGSBusiness = paramGSBusiness;
        this.logCCBusiness = logCCBusiness;
        this.prosionStatus = prosionStatus;
        this.systemConfig = systemConfig;
    }

    @Override
    public String getIdCliente(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (!prosionStatus.isActive(ProvisionEnum.SAGE))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

        ClienteAtributoCCDTO clienteAtributoSageCodCliente = new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));

        clienteAtributoSageCodCliente = clienteAtributoCCBusiness.findById(clienteAtributoSageCodCliente, false);

        if (clienteAtributoSageCodCliente == null || StringUtils.isBlank(clienteAtributoSageCodCliente.getValue()))
            return null;

        return clienteAtributoSageCodCliente.getValue();
    }

    @Override
    public String getNumeroContrato(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (!prosionStatus.isActive(ProvisionEnum.SAGE))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

        ClienteAtributoCCDTO clienteAtributoSageNContrato = new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));

        clienteAtributoSageNContrato = clienteAtributoCCBusiness.findById(clienteAtributoSageNContrato, false);

        if (clienteAtributoSageNContrato == null || StringUtils.isBlank(clienteAtributoSageNContrato.getValue()))
            return null;

        return clienteAtributoSageNContrato.getValue();
    }

    @Override
    public String alta(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            cliente = clienteCCBusiness.findById(cliente);

            String idSAGE = getIdCliente(cliente);
            String nContratoSAGE = getNumeroContrato(cliente);

            if (StringUtils.isNotBlank(idSAGE) || StringUtils.isNotBlank(nContratoSAGE))
                return null;

            if (!cliente.isFacturable())
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_NOFACTURABLE);

            if (clienteCCBusiness.esClientePotencial(cliente))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_CLIENTEPOTENCIAL);

            SClienteDTO sageClient = gossan2sageClient(cliente, idSAGE, nContratoSAGE);

            altaSageIDSync(clienteAtributoCCBusiness, getSageContext(), sageClient, systemConfig.value(Constantes.SystemConfig.CLIENTE_ID));

            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(cliente.getId().toString());
            log.setDescription("idSage=" + sageClient.getBpcnum() + " contratoSAGE=" + sageClient.getnContrato());
            log.setTxtOperacion(ILogCCBusiness.OPERACION.ALTA_SAGE.name() + " # [SageBusiness]");
            log.setClass(SageBusiness.class);
            logCCBusiness.create(log);

            return sageClient.getBpcnum();
        } catch (GSRuleException e) {
            throw new RuleException(e, e.getMessage());
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    private SClienteDTO gossan2sageClient(ClienteCCDTO clienteDTO, String idSAGE, String nContratoSAGE)
            throws RuleException, BusinessException, ApiException {
        SClienteDTO sageClient = new SClienteDTO();
        sageClient.setCodCliente(clienteDTO.getId());
        sageClient.setBpcnum(idSAGE);
        sageClient.setnContrato(nContratoSAGE);

        sageClient.setIdioma(null);

        sageClient.setNombre(clienteDTO.getTxtNombre());
        sageClient.setApellido1(clienteDTO.getTxtApellido());
        sageClient.setApellido2(clienteDTO.getTxtLastApellido());

        sageClient.setIdentificador(clienteDTO.getTxtIndfiscal());
        sageClient.setTipoIdentificador(clienteDTO.getTipoIdentificador().getId());
        sageClient.setCatCliente(String.valueOf(clienteDTO.getCatCliente().getId()));

        sageClient.setTelf1(clienteDTO.getTxtNumtelf1());
        sageClient.setTelf2(clienteDTO.getTxtNumtelf2());
        sageClient.setFax(clienteDTO.getTxtNumfax());
        sageClient.setMail(StringUtils.trim(clienteDTO.getTxtEmail()));

        clienteDTO.setFormapago(formasPagoCOBusiness.findById(clienteDTO.getFormapago()));
        sageClient.setFormaPagoBanco(clienteDTO.getFormapago().getCodN19() != null && clienteDTO.getFormapago().getCodN19().getValue() == 1);
        sageClient.setIban(clienteDTO.getTxtNumformatopago());

        if (sageClient.isFormaPagoBanco()) {
            try {
                if (IbanUtil.isValid(sageClient.getIban())) {
                    BancosGEDTO b = bancosGEBusiness
                            .findById(BancosGEDTO.builder().codBanco(StringUtils.substring(sageClient.getIban(), 0, 4)).build());
                    sageClient.setBic(b.getTxtSWIFT());
                    sageClient.setNombreBanco(b.getName());
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

        if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion() != null
                        && Objects.equals(d.getDireccion().getTipoDireccion().getId(), TipoDireccionEnum.FACTURACION.getValue())) {
                    sageClient.setfPaisNom(d.getDireccion().getLocalidad().getPaisGEDTO().getName());
                    sageClient.setfPais("ES");
                    sageClient.setfProvincia(d.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                    sageClient.setfLocalidad(d.getDireccion().getLocalidad().getName());
                    sageClient.setfCPostal(d.getDireccion().getCodPostal());
                    sageClient.setfCalle(d.getDireccion().getTxtFormatoCalle());
                }

                if (d.getDireccion().getTipoDireccion() != null
                        && Objects.equals(d.getDireccion().getTipoDireccion().getId(), TipoDireccionEnum.INSTALACION.getValue())) {
                    sageClient.setfPaisNom(d.getDireccion().getLocalidad().getPaisGEDTO().getName());
                    sageClient.setiPais("ES");
                    sageClient.setiProvincia(d.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                    sageClient.setiLocalidad(d.getDireccion().getLocalidad().getName());
                    sageClient.setiCPostal(d.getDireccion().getCodPostal());
                    sageClient.setiCalle(d.getDireccion().getTxtFormatoCalle());
                }
            }
        }

        if (sageClient.isFormaPagoBanco()) {
            // datos para dar el alta del mandato/Actualizar
            sageClient.setMandato(new SMandatoDTO());
            sageClient.getMandato().setCodCliente(clienteDTO.getId());
            ClienteAtributoCCDTO ca = clienteAtributoCCBusiness.findById(ClienteAtributoCCDTO.builder().cliente(clienteDTO)
                    .atributo(new AtributosDTO(Constantes.Atributos.Cliente.FEC_FIRMA_CONTRATO, "")).build(), false);

            if (ca == null || StringUtils.isBlank(ca.getValue())) {
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_FFC);
            }
            try {
                sageClient.getMandato().setFechaFirmaContrato(new SimpleDateFormat(Constantes.DateFormat.EU_DATE).parse(ca.getValue()));
            } catch (Exception ex) {
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_FFCNV);
            }
            ca = clienteAtributoCCBusiness.findById(ClienteAtributoCCDTO.builder().cliente(clienteDTO)
                    .atributo(new AtributosDTO(Constantes.Atributos.Cliente.LUGAR_FIRMA_CONTRATO, "")).build(), false);
            if (ca == null || StringUtils.isBlank(ca.getValue())) {
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_LFC);
            }
            sageClient.getMandato().setLugarFirmaContrato(ca.getValue());

            ReferenciasRemesaCODTO rrem = referenciasRemesaCOBusiness.findById(new ReferenciasRemesaCODTO(clienteDTO.getId()), false);
            if (rrem != null && !StringUtils.isBlank(rrem.getRefRemesa())) {
                sageClient.getMandato().setRefRemesa(rrem.getRefRemesa());
            } else {
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_MANDATO);
            }
        }

        try {
            ClienteAtributoCCDTO lang = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.Atributos.Cliente.LOCALE));
            if (lang != null && !StringUtils.isBlank(lang.getValue())) {
                sageClient.setIdioma(lang.getValue());
            } else {
                sageClient.setIdioma(Constantes.DEFAULT_LOCALE_LANG_CAT);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return sageClient;
    }

    private static synchronized void altaSageIDSync(IClienteAtributoCCBusiness clienteAtributoCCBusiness, GSContext sageContext,
            SClienteDTO sageCliente, String clienteId) throws GSBusinessException, GSRuleException, BusinessException, RuleException, ApiException {

        String ncontrato = clienteAtributoCCBusiness
                .findMaxValue(new ClienteAtributoCCDTO(null, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO)));

        if (StringUtils.equalsIgnoreCase(clienteId, Constantes.ClienteId.ESTABANELL))
            ncontrato = siguienteNumeroContratoGossanIdEstabanell(ncontrato);
        else
            ncontrato = siguienteNumeroContrato(ncontrato);

        sageCliente.setnContrato(ncontrato);

        sageContext.crearCliente(sageCliente);

        ClienteAtributoCCDTO atributo;

        atributo = new ClienteAtributoCCDTO(new ClienteCCDTO(sageCliente.getCodCliente()), new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));
        atributo.setValue(sageCliente.getBpcnum());
        clienteAtributoCCBusiness.persistir(atributo);

        atributo = new ClienteAtributoCCDTO(new ClienteCCDTO(sageCliente.getCodCliente()), new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));
        atributo.setValue(ncontrato);
        clienteAtributoCCBusiness.persistir(atributo);
    }

    /**
     * El formato del número de contrato sería TA000
     */
    private static String siguienteNumeroContrato(String numeroContrato) throws RuleException {
        if (numeroContrato == null) {
            return "TA000";
        } else {
            char letra = numeroContrato.charAt(1);
            int secuencia = Integer.parseInt(StringUtils.right(numeroContrato, 3));

            if (secuencia == 999) {
                letra++;

                if (letra >= 91) {
                    throw new RuleException("Se ha superado el límite de identificadores de dirección. Consulte con los administradores.");
                }

                return "T" + letra + "000";
            } else {
                return "T" + letra + new DecimalFormat("000").format(secuencia + 1l);
            }
        }
    }

    private static String siguienteNumeroContratoGossanIdEstabanell(String numeroContrato) throws RuleException {
        if (numeroContrato == null) {
            return "GAA0000";
        } else {
            char letra2 = numeroContrato.charAt(1);
            char letra1 = numeroContrato.charAt(2);
            int secuencia = Integer.parseInt(StringUtils.right(numeroContrato, 4));

            if (secuencia == 9999) {
                letra1++;

                if (letra1 >= 91) {
                    letra1 = 'A';
                    letra2++;
                }

                if (letra2 >= 91) {
                    throw new RuleException("Se ha superado el límite de identificadores de dirección. Consulte con los administradores.");
                }

                return "G" + letra2 + letra1 + "0000";
            } else {
                return "G" + letra2 + letra1 + new DecimalFormat("0000").format(secuencia + 1l);
            }
        }
    }

    @Override
    public void actualizar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            cliente = clienteCCBusiness.findById(cliente);

            String idSAGE = getIdCliente(cliente);
            String nContratoSAGE = getNumeroContrato(cliente);

            if (StringUtils.isBlank(idSAGE) || StringUtils.isBlank(nContratoSAGE))
                return;

            if (!cliente.isFacturable())
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_NOFACTURABLE);

            if (clienteCCBusiness.esClientePotencial(cliente))
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_CLIENTEPOTENCIAL);

            getSageContext().actualizarCliente(gossan2sageClient(cliente, idSAGE, nContratoSAGE));
        } catch (GSRuleException e) {
            throw new RuleException(e, e.getMessage());
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    private GSContext getSageContext() throws BusinessException {
        String urlService = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);

        if (StringUtils.isBlank(urlService))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE.getKey()));

        String userKey = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_KEY);

        if (StringUtils.isBlank(userKey))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.INTEGRACION_SAGE_KEY.getKey()));

        return new GSContextImpl(urlService, userKey, paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_SOCIETAT, "RFER"));
    }

    private ConsultaImpagoAPIImpl getSageImpagosContext() throws BusinessException {
        String urlService = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_URL_SERVICE);

        if (StringUtils.isBlank(urlService))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X,
                    FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_URL_SERVICE.getKey()));

        String username = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_USERNAME);

        if (StringUtils.isBlank(username))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_USERNAME.getKey()));

        String password = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_PASSWORD);

        if (StringUtils.isBlank(password))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_PASSWORD.getKey()));

        return new ConsultaImpagoAPIImpl(urlService, username, password);
    }

    @Override
    public List<ImpagoDTO> obtenerImpagos() throws BusinessException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            return getSageContext().obtenerImpagos();
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public Set<String> obtenerImpagosNew() throws BusinessException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE_IMPAGOS))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage Impagos no está activo");

            return getSageImpagosContext().obtenerImpagosNew();
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public void actualizarImpagos(ImpagoDTO dto) throws BusinessException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            getSageContext().actualizarImpagos(dto);
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }

    }

    @Override
    public int getStatusFactures(String factura) throws BusinessException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            return getSageContext().getStatusFactures(factura);
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public int pagarFactura(String factura) throws BusinessException {
        try {
            if (!prosionStatus.isActive(ProvisionEnum.SAGE))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Sage no está activo");

            String pagoBanc = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_PAGO_BANC);

            if (StringUtils.isBlank(pagoBanc))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.INTEGRACION_SAGE_PAGO_BANC.getKey()));

            return getSageContext().pagarFactura(factura, pagoBanc);
        } catch (GSBusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }
}
