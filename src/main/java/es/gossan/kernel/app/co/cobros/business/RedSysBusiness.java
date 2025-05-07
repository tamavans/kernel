package es.gossan.kernel.app.co.cobros.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonProperty;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.ErrorRedSysEnumDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoEnum;
import es.gossan.common.dto.app.co.cobros.ParamDTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.redsys.RedSysData;
import es.gossan.kernel.app.co.cobros.redsys.RedSysResponseData;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RedSysBusiness implements IRedSysBusiness {

    private static final Logger logger = LoggerFactory.getLogger(RedSysBusiness.class);

    private IPayLogCOBusiness payLogCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IUtilsMessages utilsMessages;
    private IClienteCCBusiness clienteCCBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private RestTemplate restTemplate;

    private static final String TYPE_TRANSACTION_DELETE_REFERENCE = "44";
    private static final String ERROR_REFERENCIA_ESTA_DE_BAJA = "SIS0467";
    private static final String DS_MERCHAN_PARAMETERS = "Ds_MerchantParameters";
    private static final String DS_SIGNATURE_VERSION = "Ds_SignatureVersion";
    private static final String DS_SIGNATURE = "Ds_Signature";

    private void deleteReference(Long codCliente) throws RuleException, BusinessException, ApiException {
        ClienteCCDTO cliente = null;

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        this.deleteReference(cliente);
    }

    @Override
    public void sendCharge(CarteraCODTO cartera) throws RuleException, BusinessException, ApiException {
        if (cartera == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        PayDTO pay = null;
        RestRequestDTO restRequest = null;
        RestResponseDTO restResponse = null;
        RedSysResponseDTO redSysResponse = null;

        pay = this.genPayReferenceWithSign(cartera, paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_ACTION_REST));
        restRequest = new RestRequestDTO(pay.getParams());

        restResponse = this.rest(restRequest, pay.getAction());

        if (StringUtils.isNotBlank(restResponse.errorCode)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_ERROR_PETICION, restResponse.errorCode,
                    ErrorRedSysEnumDTO.getMessage(restResponse.errorCode)));
        } else {
            redSysResponse = new RedSysResponseDTO();

            redSysResponse.setParams(restResponse.dsMerchantParameters);
            redSysResponse.setSignature(restResponse.dsSignature);

            this.processPaySign(redSysResponse);
        }
    }

    @Override
    public void deleteReference(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        PayDTO pay = null;
        RestRequestDTO restRequest = null;
        RestResponseDTO restResponse = null;
        RedSysResponseDTO redSysResponse = null;

        if (Objects.equals(cliente.getFormapago().getIndTipo(), FormaPagoEnum.TARJETA.getValue())
                && StringUtils.isNotBlank(cliente.getTxtNumformatopago()) && cliente.getFecHastaNumFormatoPago() != null) {
            pay = this.genDeleteReferenceWithSign(cliente, paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_ACTION_REST));
            restRequest = new RestRequestDTO(pay.getParams());

            restResponse = this.rest(restRequest, pay.getAction());

            if (StringUtils.isNotBlank(restResponse.errorCode)) {
                if (restResponse.errorCode.equalsIgnoreCase(ERROR_REFERENCIA_ESTA_DE_BAJA)) {
                    this.processDeleteReference(cliente.getId());
                } else {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_ERROR_PETICION, restResponse.errorCode,
                            ErrorRedSysEnumDTO.getMessage(restResponse.errorCode)));
                }
            } else {
                redSysResponse = new RedSysResponseDTO();

                redSysResponse.setParams(restResponse.dsMerchantParameters);
                redSysResponse.setSignature(restResponse.dsSignature);

                this.processPaySign(redSysResponse);
            }
        }
    }

    private ClienteCCDTO processDeleteReference(Long codCliente) throws RuleException, BusinessException, ApiException {
        ClienteCCDTO cliente = null;

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        cliente.setFormapago(new FormaPagoCODTO(Long.parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.FORMA_PAGO_DESVINCULAR_TARJETA))));
        cliente.setTxtNumformatopago(null);
        cliente.setFecHastaNumFormatoPago(null);
        return clienteCCBusiness.modify(cliente);
    }

    private PayDTO genDeleteReferenceWithSign(ClienteCCDTO cliente, String action) throws RuleException, BusinessException, ApiException {

        if (cliente == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        String order = payLogCOBusiness.newOrder();

        PayLogCODTO pyLog = new PayLogCODTO();
        pyLog.setCodCartera(null);
        pyLog.setCodCliente(cliente.getId());
        pyLog.setTxtOrder(order);

        PayDTO payDTO = new PayDTO();
        payDTO.setAction(action);
        payDTO.setType(RedSysData.TYPE);

        String codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO_TOKENIZACION);
        if (StringUtils.isBlank(codigoComercio)) {
            codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO);
        }

        String terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL_TOKENIZACION);
        if (StringUtils.isBlank(terminal)) {
            terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL);
        }

        String keyHash = findKeyHash(codigoComercio, terminal);

        RedSysData rsData = RedSysData.build()

                .setKeyHash(keyHash)

                .setProductDescription("Borrar referencia cliente " + cliente.getId())

                .setCodigoComercio(codigoComercio)

                .setIdentifier(cliente.getTxtNumformatopago())

                .setOrder(order)

                .setTerminal(terminal)

                .setTransactionType(TYPE_TRANSACTION_DELETE_REFERENCE);

        String jsonBase64 = rsData.get();
        payDTO.setParams(new ArrayList<>(3));
        payDTO.getParams().add(new ParamDTO(DS_MERCHAN_PARAMETERS, jsonBase64));
        pyLog.setTxtEnvio(payDTO.getString());
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE_VERSION, RedSysData.ALGORITMO));
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE, rsData.signature(jsonBase64)));

        payLogCOBusiness.create(pyLog);

        return payDTO;
    }

    private String findReferencia(CarteraCODTO cartera) throws BusinessException, RuleException, ApiException {
        FormaPagoCODTO formaPago = null;
        ClienteCCDTO cliente = null;

        formaPago = formasPagoCOBusiness.findById(new FormaPagoCODTO(cartera.getIndFormapago()));

        if (Objects.equals(formaPago.getIndTipo(), FormaPagoEnum.TARJETA.getValue())) {
            return cartera.getTxtNumformatopago();
        }

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

        if (Objects.equals(cliente.getFormapago().getIndTipo(), FormaPagoEnum.TARJETA.getValue())) {
            return cliente.getTxtNumformatopago();
        }

        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_ERROR_TARJETA_NO_ENCONTRADA));
    }

    private PayDTO genPayReferenceWithSign(CarteraCODTO cartera, String action) throws RuleException, BusinessException, ApiException {

        if (cartera == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        String order = payLogCOBusiness.newOrder();

        PayLogCODTO pyLog = new PayLogCODTO();
        pyLog.setCodCartera(cartera.getId());
        pyLog.setCodCliente(null);
        pyLog.setTxtOrder(order);

        PayDTO payDTO = new PayDTO();
        payDTO.setAction(action);
        payDTO.setType(RedSysData.TYPE);

        String codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO_TOKENIZACION);
        if (StringUtils.isBlank(codigoComercio)) {
            codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO);
        }

        String terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL_TOKENIZACION);
        if (StringUtils.isBlank(terminal)) {
            terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL);
        }

        String keyHash = findKeyHash(codigoComercio, terminal);

        RedSysData rsData = RedSysData.build()

                .setKeyHash(keyHash)

                .setProductDescription(cartera.getFactura().getNumFactura())

                .setCodigoComercio(codigoComercio)

                .setIdentifier(this.findReferencia(cartera))

                .setOrder(order)

                .setTerminal(terminal)

                .setTransactionType("0")

                .setImporte(StringUtils.replace(StringUtils.replace(new DecimalFormat(RedSysData.FORMATO).format(cartera.getImpDebe()), ".", ""), ",",
                        ""))

                .setMoneda(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_MONEDA));

        String jsonBase64 = rsData.get();
        payDTO.setParams(new ArrayList<>(3));
        payDTO.getParams().add(new ParamDTO(DS_MERCHAN_PARAMETERS, jsonBase64));
        pyLog.setTxtEnvio(payDTO.getString());
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE_VERSION, RedSysData.ALGORITMO));
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE, rsData.signature(jsonBase64)));

        payLogCOBusiness.create(pyLog);

        return payDTO;
    }

    @Override
    public PayDTO genCreateReferenceWithSign(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {

        if (cliente == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        String order = payLogCOBusiness.newOrder();

        PayLogCODTO pyLog = new PayLogCODTO();
        pyLog.setCodCartera(null);
        pyLog.setCodCliente(cliente.getId());
        pyLog.setTxtOrder(order);

        PayDTO payDTO = new PayDTO();
        payDTO.setAction(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_ACTION));
        payDTO.setType(RedSysData.TYPE);

        String codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO_TOKENIZACION);
        if (StringUtils.isBlank(codigoComercio)) {
            codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO);
        }

        String terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL_TOKENIZACION);
        if (StringUtils.isBlank(terminal)) {
            terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL);
        }

        String keyHash = findKeyHash(codigoComercio, terminal);

        RedSysData rsData = RedSysData.build()

                .setKeyHash(keyHash)

                .setProductDescription("Crear referencia cliente " + cliente.getId())

                .setUrlKO(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_KO_REFERENCIA))

                .setUrlOK(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_OK_REFERENCIA))

                .setUrlPOST(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_BE))

                .setImporte("0")

                .setMoneda(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_MONEDA))

                .setIdentifier("REQUIRED")

                .setCodigoComercio(codigoComercio)

                .setOrder(order)

                .setTerminal(terminal)

                .setTransactionType("0");

        String jsonBase64 = rsData.get();
        payDTO.setParams(new ArrayList<>(3));
        payDTO.getParams().add(new ParamDTO(DS_MERCHAN_PARAMETERS, jsonBase64));
        pyLog.setTxtEnvio(payDTO.getString());
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE_VERSION, RedSysData.ALGORITMO));
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE, rsData.signature(jsonBase64)));

        payLogCOBusiness.create(pyLog);

        return payDTO;
    }

    @Override
    public PayDTO genPayWithSign(FacturaBIDTO f) throws RuleException, BusinessException, ApiException {
        return this.genPayWithSign(f, false);
    }

    @Override
    public PayDTO genPayWithSign(FacturaBIDTO f, boolean forBizum) throws RuleException, BusinessException, ApiException {

        if (f == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        CarteraCODTO cartera = null;
        List<CarteraCODTO> listCartera = carteraCOBusiness.find(CarteraCODTO.builder().factura(f).build());
        if (listCartera != null && listCartera.size() == 1) {
            cartera = listCartera.get(0);
        }

        if (cartera == null || cartera.getImpDebe() == null || cartera.getImpDebe().doubleValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        String order = payLogCOBusiness.newOrder();
        PayLogCODTO pyLog = new PayLogCODTO();
        pyLog.setCodCartera(cartera.getId());
        pyLog.setTxtOrder(order);

        PayDTO payDTO = new PayDTO();

        String codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO);

        String terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL);

        String keyHash = findKeyHash(codigoComercio, terminal);

        payDTO.setAction(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_ACTION));
        payDTO.setType(RedSysData.TYPE);

        RedSysData rsData = RedSysData.build().setCodigoComercio(codigoComercio)

                .setImporte(StringUtils.replace(StringUtils.replace(new DecimalFormat(RedSysData.FORMATO).format(cartera.getImpDebe()), ".", ""), ",",
                        ""))

                .setKeyHash(keyHash)

                .setMoneda(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_MONEDA))

                .setOrder(order)

                .setTerminal(terminal)

                .setUrlKO(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_KO))

                .setUrlOK(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_OK))

                .setUrlPOST(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_BE))

                .setTransactionType("0")

                .setPaymethods(forBizum ? "z" : null)

                .setProductDescription(cartera.getFactura().getNumFactura());

        String jsonBase64 = rsData.get();
        payDTO.setParams(new ArrayList<>(3));
        payDTO.getParams().add(new ParamDTO(DS_MERCHAN_PARAMETERS, jsonBase64));
        pyLog.setTxtEnvio(payDTO.getString());
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE_VERSION, RedSysData.ALGORITMO));
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE, rsData.signature(jsonBase64)));

        payLogCOBusiness.create(pyLog);

        return payDTO;
    }

    private PayDTO genPayEmailSmsSign(CarteraCODTO cartera, String action) throws RuleException, BusinessException, ApiException {

        if (cartera == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        ClienteCCDTO cliente = null;
        cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));
        if (cliente == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        String order = payLogCOBusiness.newOrder();
        PayLogCODTO pyLog = new PayLogCODTO();
        pyLog.setCodCartera(cartera.getId());
        pyLog.setTxtOrder(order);

        PayDTO payDTO = new PayDTO();

        String codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO_PAYGOLD);
        if (StringUtils.isBlank(codigoComercio)) {
            codigoComercio = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_CODIGO_COMERCIO);
        }

        String terminal = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_TERMINAL_PAYGOLD);

        String keyHash = findKeyHash(codigoComercio, terminal);

        String expirydate = null;
        String expiryDay = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_PAYGOLD_EXPIRY_DAY);
        if (expiryDay != null) {
            Calendar calendar;
            calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, Integer.parseInt(expiryDay));
            expirydate = (new SimpleDateFormat(RedSysData.FORMATO_EXPIRYDATE)).format(UtilsEnum.instance.limpiarFecha(calendar.getTime()));
        }

        payDTO.setAction(action);
        payDTO.setType(RedSysData.TYPE);

        RedSysData rsData = RedSysData.build().setCodigoComercio(codigoComercio)

                .setImporte(StringUtils.replace(StringUtils.replace(new DecimalFormat(RedSysData.FORMATO).format(cartera.getImpDebe()), ".", ""), ",",
                        ""))

                .setKeyHash(keyHash)

                .setMoneda(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_MONEDA))

                .setOrder(order)

                .setTerminal(terminal)

                .setUrlPOST(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_URL_BE))

                .setTransactionType("F")

                .setProductDescription(cartera.getFactura().getNumFactura())

                .setExpirydate(expirydate);

        if (!StringUtils.isBlank(cliente.getTxtEmail())) {
            rsData.setCustomerMail(cliente.getTxtEmail());
        }

        if (!StringUtils.isBlank(cliente.getTxtNumtelf1()) && UtilsEnum.instance.esTelefonoMovil(cliente.getTxtNumtelf1())) {
            rsData.setCustomerMobile(cliente.getTxtNumtelf1());
        } else if (!StringUtils.isBlank(cliente.getTxtNumtelf2()) && UtilsEnum.instance.esTelefonoMovil(cliente.getTxtNumtelf2())) {
            rsData.setCustomerMobile(cliente.getTxtNumtelf2());
        }

        if (StringUtils.isBlank(rsData.getCustomerMail()) && StringUtils.isBlank(rsData.getCustomerMobile())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_PAYGOLD_EMAIL_MOVIL_CLIENTE_REQUERIDO));
        }

        String jsonBase64 = rsData.get();
        payDTO.setParams(new ArrayList<>(3));
        payDTO.getParams().add(new ParamDTO(DS_MERCHAN_PARAMETERS, jsonBase64));
        pyLog.setTxtEnvio(payDTO.getString());
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE_VERSION, RedSysData.ALGORITMO));
        payDTO.getParams().add(new ParamDTO(DS_SIGNATURE, rsData.signature(jsonBase64)));

        payLogCOBusiness.create(pyLog);

        return payDTO;

    }

    @Override
    public void sendPayEmailSms(CarteraCODTO cartera) throws RuleException, BusinessException, ApiException {
        PayDTO pay = null;
        RestRequestDTO restRequest = null;
        RestResponseDTO restResponse = null;

        pay = this.genPayEmailSmsSign(cartera, paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_ACTION_REST));
        restRequest = new RestRequestDTO(pay.getParams());

        restResponse = this.rest(restRequest, pay.getAction());

        if (StringUtils.isNotBlank(restResponse.errorCode)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_ERROR_PETICION, restResponse.errorCode,
                    ErrorRedSysEnumDTO.getMessage(restResponse.errorCode)));
        }
    }

    private void processAssignReference(Long codCliente, String referencia, String caducidad) throws BusinessException, RuleException, ApiException {
        GregorianCalendar gc = null;
        ClienteCCDTO cliente = null;

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        // La caduciad viene como YYMM
        gc = new GregorianCalendar();
        gc.set(Integer.parseInt("20" + StringUtils.left(caducidad, 2)), Integer.parseInt(StringUtils.right(caducidad, 2)), -1);

        cliente.setFormapago(new FormaPagoCODTO(Long.parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.FORMA_PAGO_VINCULAR_TARJETA))));
        cliente.setTxtNumformatopago(referencia);
        cliente.setFecHastaNumFormatoPago(UtilsEnum.instance.limpiarFecha(gc.getTime()));
        clienteCCBusiness.modify(cliente);
    }

    private CarteraCODTO payDebt(Long codCartera, String comercio, String terminal) throws RuleException, BusinessException, ApiException {
        CarteraCODTO cartera = null;

        // 2 buscamos la deuda en cartera
        cartera = carteraCOBusiness.findById(new CarteraCODTO(codCartera), false);
        if (cartera == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_DEUDA_NO_ENCONTRADA));

        // buscamos factura si en cartera tenemos indicado el nunFactInterno, si no está indicado es porque es una refinanciación
        if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
            cartera.setFactura(facturaBIBusiness.findHeader(cartera.getFactura()));
        }

        // 3 Prepramos y realizamos el pago
        CollectionsCODTO pago = new CollectionsCODTO();

        if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
            pago.setNumfactinterno(cartera.getFactura().getId());
        }

        if (cartera.getFactura() != null && cartera.getFactura().getNumFactura() != null) {
            pago.setNumFact(cartera.getFactura().getNumFactura());
        }

        pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
        pago.setCodCentroEmisor(0);
        pago.setCodCliente(cartera.getCodCliente());
        pago.setImporte(cartera.getImpSaldo());
        pago.setRealizaPago(2);
        pago.setCodProceso(CodigoProcesoPagoEnum.PAGO_TARJETA.getValue()); // 3
        pago.setCodFormaPago(0l);
        pago.setTxtFormaPago("");
        pago.setFecIntro(new Date());
        pago.setFecCargo(new Date());
        pago.setTxtObservaciones("PASARELA_PAGO: [ REDSYS ] COMERCIO: " + comercio + " TERMINAL: " + terminal);
        pago.setFecCargo(new Date());
        pago.setCodIntroCartera(cartera.getId());
        pago.setCheckBloqueaoCliente(Boolean.FALSE);

        Long i = collectionCOBusiness.vfnPagos(pago);
        if (i == null || i.intValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_PAGO_NO_REALIZADO));
        }

        return cartera;
    }

    private String findKeyHash(String codigoComercio, String terminal) throws BusinessException {
        String keyHash = null;

        /**
         * Busco con el código del comercio
         */

        // El terminal es informado con 3 dígitos, lo busco
        keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH.name() + codigoComercio + terminal);

        // Si no existe el keyHash con el terminal con 3 dígito
        if (StringUtils.isBlank(keyHash)) {
            keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH.name() + codigoComercio + Integer.parseInt(terminal));
        }

        // Si llegado a este punto no existe el keyHash busco sin el identificador del terminal
        if (StringUtils.isBlank(keyHash)) {
            keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH + codigoComercio);
        }

        /**
         * Busco sin el código del comercio para mantener compatibilidad
         */

        // El terminal es informado con 3 dígitos, lo busco
        if (StringUtils.isBlank(keyHash)) {
            keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH.name() + terminal);
        }

        // Si no existe el keyHash con el terminal con 3 dígito
        if (StringUtils.isBlank(keyHash)) {
            keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH.name() + Integer.parseInt(terminal));
        }

        // Si llegado a este punto no existe el keyHash busco sin el identificador del terminal
        if (StringUtils.isBlank(keyHash)) {
            keyHash = paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH);
        }

        return keyHash;
    }

    @Override
    public CarteraCODTO processPaySign(RedSysResponseDTO dto) throws RuleException, BusinessException, ApiException {
        CarteraCODTO cartera = null;
        RedSysResponseData data = null;
        String keyHash = null;

        logger.info("Signature: " + dto.getSignature());
        logger.info("Params: " + dto.getParams());

        data = RedSysResponseData.build().setParams(dto.getParams()).setSignature(dto.getSignature());

        keyHash = findKeyHash(data.getComercio(), data.getTerminal());

        if (data.isValid(keyHash)) {
            if (data.esOperacionAutorizada()) {

                // 1 localizamos el pedido
                PayLogCODTO paylog = new PayLogCODTO();
                paylog.setTxtOrder(data.getOrder());
                paylog = payLogCOBusiness.getByOrder(paylog);
                if (paylog == null || (paylog.getCodCartera() == null && paylog.getCodCliente() == null))
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

                if (paylog.getCodCartera() != null) {
                    cartera = this.payDebt(paylog.getCodCartera(), data.getComercio(), data.getTerminal());
                } else {
                    if (data.getTransactionType().equals(TYPE_TRANSACTION_DELETE_REFERENCE)) {
                        this.processDeleteReference(paylog.getCodCliente());
                    } else {
                        try {
                            // Intentamos eliminar la referencia en caso de ya tener una establecida
                            // En caso de error seguiremos hacia delante
                            // Esta operación debería de consolidarse en BD si no hay error aunque se produzca un error posterior,
                            // actualmente no se consolidada ya que está dentro de una transación
                            this.deleteReference(paylog.getCodCliente());
                        } catch (RuleException | BusinessException e) {
                            logger.error(e.getMessage(), e);
                        }
                        this.processAssignReference(paylog.getCodCliente(), data.getMerchantIdentifier(), data.getExpiryDate());
                    }
                }

                // 4 se actualiza el pedido como pagado
                paylog = new PayLogCODTO();
                paylog.setTxtOrder(data.getOrder());
                paylog.setIndEjecutado(1);
                paylog.setTxtRespuesta(StringUtils.substring(dto.getParams(), 0, 1500));
                payLogCOBusiness.modify(paylog);
            } else {
                PayLogCODTO paylog = new PayLogCODTO();
                paylog.setTxtOrder(data.getOrder());
                paylog.setIndEjecutado(2);
                paylog.setTxtRespuesta(StringUtils.substring(dto.getParams(), 0, 1500));
                payLogCOBusiness.modify(paylog);
            }
        } else {
            logger.error("La firma no coincide: " + data.getOrder() + " KeyHash: " + keyHash);
            logger.error(dto.getParams());
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_FIRMA_NO_COINCIDE));
        }

        return cartera;
    }

    private static class RestRequestDTO {
        @JsonProperty(DS_MERCHAN_PARAMETERS)
        public String dsMerchantParameters;

        @JsonProperty(DS_SIGNATURE_VERSION)
        public String dsSignatureVersion;

        @JsonProperty(DS_SIGNATURE)
        public String dsSignature;

        public RestRequestDTO() {

        }

        public RestRequestDTO(List<ParamDTO> param) {
            for (ParamDTO paramLoop : param) {
                if (paramLoop.getKey().equalsIgnoreCase(DS_MERCHAN_PARAMETERS)) {
                    dsMerchantParameters = paramLoop.getValue();
                } else if (paramLoop.getKey().equalsIgnoreCase(DS_SIGNATURE_VERSION)) {
                    dsSignatureVersion = paramLoop.getValue();
                } else if (paramLoop.getKey().equalsIgnoreCase(DS_SIGNATURE)) {
                    dsSignature = paramLoop.getValue();
                }
            }
        }
    }

    private static class RestResponseDTO extends RestRequestDTO {
        public String errorCode;

        @SuppressWarnings("unused")
        public RestResponseDTO() {
            // No hacemos nada
        }
    }

    private RestResponseDTO rest(RestRequestDTO redSysRequest, String action) throws BusinessException {
        RestResponseDTO redSysResponse = null;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            ResponseEntity<RestResponseDTO> responseEntity = restTemplate.exchange(action, HttpMethod.POST,
                    new HttpEntity<RestRequestDTO>(redSysRequest, headers), RestResponseDTO.class);

            if (responseEntity.getBody() != null) {
                redSysResponse = responseEntity.getBody();
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (redSysResponse == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Respuesta de RedSYS no recibida");
        }

        return redSysResponse;
    }

    public void setPayLogCOBusiness(IPayLogCOBusiness payLogCOBusiness) {
        this.payLogCOBusiness = payLogCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
}
