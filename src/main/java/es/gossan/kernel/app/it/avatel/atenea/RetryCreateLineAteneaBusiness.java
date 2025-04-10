package es.gossan.kernel.app.it.avatel.atenea;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.it.atenea.model.customer.AteneaDocumentType;
import es.gossan.it.atenea.model.customer.CustomerType;
import es.gossan.it.atenea.model.line.create.AteneaTimeZone;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.it.atenea.model.line.create.Customer;
import es.gossan.it.atenea.model.line.create.Language;
import es.gossan.it.atenea.model.line.create.Limits;
import es.gossan.it.atenea.model.line.create.Line;
import es.gossan.it.atenea.model.line.create.Portability;
import es.gossan.it.atenea.model.line.create.Restrictions;
import es.gossan.it.atenea.model.line.create.ShareLine;
import es.gossan.it.atenea.model.line.create.SubscriberLine;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.ge.direccion.business.IPaisGEBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.app.pr.business.IServiciosAteneaPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RetryCreateLineAteneaBusiness implements IRetryCreateLineAteneaBusiness {

    private static final long serialVersionUID = 1115790693625371939L;
    private static Logger logger = LoggerFactory.getLogger(RetryCreateLineAteneaBusiness.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private IServiciosAteneaPRBusiness serviciosAteneaPRBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IDoAteneaRetryRequest doAteneaRetryRequest;
    private IUtilsMessages utilsMessages;

    @Override
    public String send(Long codCliente, Long codAbonado) throws RuleException, BusinessException, ApiException {

        ClienteCCDTO customer = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));
        AbonadosCCDTO subscriber = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(codAbonado));
        subscriber.setServicios(abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado))));

        boolean modeAddtionalLine = false;
        String fatherMsisdn = "";

        if (subscriber.getCodAbonadoPadre() != null) {

            AbonadosCCDTO subscriberFather = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));

            if (UtilsEnum.instance.esTelefonoMovil(subscriberFather.getTxtTerminal())) {
                modeAddtionalLine = true;
                fatherMsisdn = subscriberFather.getTxtTerminal();

                AbonadoAtributoCCDTO subscriberIDOrden = abonadoAtributoCCBusiness.findById(new AbonadoAtributoCCDTO(
                        new AbonadosCCDTO(subscriber.getId()), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID)), false);
                AbonadoAtributoCCDTO fatherIDOrden = abonadoAtributoCCBusiness.findById(new AbonadoAtributoCCDTO(
                        new AbonadosCCDTO(subscriber.getCodAbonadoPadre()), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID)), false);

                // si no está instalado y tiene el mismo orden id, enviamos padre e hijos.
                if (subscriberIDOrden != null && fatherIDOrden != null
                        && StringUtils.equalsIgnoreCase(subscriberIDOrden.getValue(), fatherIDOrden.getValue())
                        && subscriberFather.getFecInstalacion() == null) {
                    subscriber = subscriberFather;
                    modeAddtionalLine = false;
                }
            }
        }

        subscriber.setSubscribersChild(abonadosCCBusiness.getChilds(new AbonadosCCDTO(subscriber.getId())));
        subscriber.setAtributos(abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()))));
        if (subscriber.getSubscribersChild() != null)
            for (AbonadosCCDTO child : subscriber.getSubscribersChild())
                child.setAtributos(abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(child.getId()))));

        CreateSubscriberLine atenealine = null;
        if (modeAddtionalLine) {
            atenealine = createAdditional(customer, subscriber, fatherMsisdn);
        } else {
            atenealine = createAteneaLine(customer, subscriber);
        }

        return doAteneaRetryRequest.retry(subscriber, atenealine);
    }

    private CreateSubscriberLine createAteneaLine(ClienteCCDTO customer, AbonadosCCDTO subscriber) throws RuleException, ApiException {
        CreateLine createLine = new CreateLine();

        Customer ateneaCustomer = addCustomer(customer);
        createLine.setCustomer(ateneaCustomer);

        SubscriberLine principalLine = addPrincipalLine(subscriber);
        createLine.setSubscribers(principalLine);

        addAddtionalLine(principalLine, subscriber);
        return createLine;
    }

    private CreateAdditionalLine createAdditional(ClienteCCDTO customer, AbonadosCCDTO subscriber, String fatherMsisdn)
            throws RuleException, ApiException {
        CreateAdditionalLine createLine = new CreateAdditionalLine();
        createLine.setCustomer(addCustomer(customer));

        SubscriberLine principalLine = addPrincipalLine(subscriber);

        createLine.setParentMsisdn(fatherMsisdn);
        createLine.setSubscribers(principalLine);
        return createLine;
    }

    private Customer addCustomer(ClienteCCDTO customer) throws ApiException {
        Customer ateneaCustomer = new Customer();

        ateneaCustomer.setCustomerId(String.valueOf(customer.getId()));
        ateneaCustomer.setDocument(customer.getTxtIndfiscal());
        ateneaCustomer.setDocumentType(AteneaDocumentType.ofGossan(customer.getTipoIdentificador().getId()).value());

        if (customer.getNacionalidad() != null) {
            PaisGEDTO nation = null;
            try {
                nation = paisGEBusiness.findById(new PaisGEDTO(customer.getNacionalidad().getId()));
            } catch (BusinessException | RuleException be) {
                logger.error(be.getMessage(), be);
            }
            if (nation != null)
                ateneaCustomer.setNacionalidad(nation.getName());
            else
                ateneaCustomer.setNacionalidad(String.valueOf(customer.getNacionalidad().getId()));
        }
        if (customer.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.CIF.getValue())) {
            ateneaCustomer.setType(CustomerType.EMPRESA.value());
            ateneaCustomer.setSocialReason(customer.getName());
        } else {
            ateneaCustomer.setType(CustomerType.PARTICULAR.value());
            ateneaCustomer.setFirstName(customer.getTxtApellido());
            ateneaCustomer.setLastName(customer.getTxtLastApellido());
            ateneaCustomer.setName(customer.getName());
        }

        return ateneaCustomer;
    }

    private SubscriberLine addPrincipalLine(AbonadosCCDTO subscriber) throws RuleException, ApiException {
        SubscriberLine principalLine = new SubscriberLine();
        principalLine.setMsisdn(subscriber.getTxtTerminal());

        configureOfferId(principalLine, subscriber.getPaquete().getId(), subscriber.getServicios());

        Map<Long, String> attributes = subscriber.getAttributeMap();
        principalLine.setIccid(attributes.get(Constantes.Atributos.Telefonia.MOVIL_ICCID));

        setupPortability(principalLine, attributes);

        setupRestrictions(principalLine, attributes);

        setupLmits(principalLine, attributes);

        return principalLine;
    }

    private void configureOfferId(Line line, Long gossanOfferId, List<AbonadoServicioCCDTO> abonadoServicios) throws RuleException, ApiException {
        try {
            Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct = serviciosAteneaPRBusiness.mapServicicesByPackage(gossanOfferId);

            Optional<Long> ateneaProduct = getAteneaProduct(mapServiciosAteneaProduct, gossanOfferId);
            if (!ateneaProduct.isPresent()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_PACKAGE_NOT_CONFIG));
            }

            line.setOfferId(ateneaProduct.get());

            List<Integer> bonus = getAteneaBonus(mapServiciosAteneaProduct, abonadoServicios);
            if (!bonus.isEmpty()) {
                line.setBonusIds(bonus);
            }
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_PACKAGE_NOT_CONFIG));
        }
    }

    private List<Integer> getAteneaBonus(Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct, List<AbonadoServicioCCDTO> abonadoServicios) {
        List<Integer> bonus = new ArrayList<>();

        if (abonadoServicios != null) {
            ServiciosAteneaPRDTO ateneaService = null;
            for (AbonadoServicioCCDTO selecteService : abonadoServicios) {
                if (mapServiciosAteneaProduct.containsKey(selecteService.getServicio().getId())) {
                    ateneaService = mapServiciosAteneaProduct.get(selecteService.getServicio().getId());
                    if (ateneaService.getIndTipo() != null && ateneaService.getIndTipo().intValue() == 1) {
                        bonus.add(Integer.parseInt(ateneaService.getCodAtenea()));
                    }
                }
            }
        }
        return bonus;
    }

    private Optional<Long> getAteneaProduct(Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct, Long gossanOfferId)
            throws RuleException, ApiException {
        try {
            ServiciosAteneaPRDTO serviceAtenea = null;
            List<PaqueteServicioMKDTO> packServices = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(gossanOfferId)));
            for (PaqueteServicioMKDTO service : packServices) {
                if (service.getbIndOpcional()) {
                    serviceAtenea = mapServiciosAteneaProduct.get(service.getServicio().getId());
                    if (serviceAtenea != null && serviceAtenea.getIndTipo().intValue() == 0)
                        return Optional.of(Long.parseLong(serviceAtenea.getCodAtenea()));
                }
            }
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
        }
        return Optional.empty();
    }

    private void setupPortability(Line line, Map<Long, String> attributes) throws RuleException, ApiException {
        if (attributes.getOrDefault(Constantes.Atributos.Telefonia.MOVIL_TIPO_ALTA, "").equals(Constantes.Provision.TIPO_ALTA_MOVIL_PORTABILIDAD)) {
            line.setPortability(new Portability());
            line.getPortability().setIccid(attributes.get(Constantes.Atributos.Telefonia.MOVIL_ICCID_DONANTE));

            String portDate = attributes.get(Constantes.Atributos.Telefonia.MOVIL_FEC_PORTABILIDAD);
            if (!StringUtils.isBlank(portDate)) {
                try {
                    line.getPortability().setChangeWindow(new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT).parse(portDate));
                } catch (ParseException pe) {
                    throw new RuleException(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_BAD_WINDOW_CHANGE, pe);
                }
            }

            String otherTitularFiscalId = attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_FISCAL_ID);
            if (!StringUtils.isBlank(otherTitularFiscalId)) {
                line.getPortability().setChildCustomer(new Customer());
                line.getPortability().getChildCustomer().setDocument(otherTitularFiscalId);
                line.getPortability().getChildCustomer().setDocumentType(AteneaDocumentType
                        .ofGossan(Long.parseLong(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_FISCAL_TIPO))).value());

                PaisGEDTO nation = null;

                Long codNation = Long.parseLong(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_NACIONALIDAD));
                try {
                    nation = paisGEBusiness.findById(new PaisGEDTO(codNation));
                } catch (BusinessException | RuleException be) {
                    logger.error(be.getMessage(), be);
                }
                if (nation != null)
                    line.getPortability().getChildCustomer().setNacionalidad(nation.getName());
                else
                    line.getPortability().getChildCustomer().setNacionalidad(String.valueOf(codNation));

                if (AteneaDocumentType.CIF.value() == line.getPortability().getChildCustomer().getDocumentType().intValue()) {
                    line.getPortability().getChildCustomer().setType(CustomerType.EMPRESA.value());
                    line.getPortability().getChildCustomer().setSocialReason(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_NOMBRE));
                } else {
                    line.getPortability().getChildCustomer().setType(CustomerType.PARTICULAR.value());
                    line.getPortability().getChildCustomer().setName(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_NOMBRE));
                    line.getPortability().getChildCustomer()
                            .setFirstName(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_PRIMER_APELLIDO));
                    line.getPortability().getChildCustomer()
                            .setLastName(attributes.get(Constantes.Atributos.Telefonia.MOVIL_TITULAR_SEGUNDO_APELLIDO));
                }
            }
        }
    }

    private void setupRestrictions(Line line, Map<Long, String> attributes) {
        line.setRestrictions(new Restrictions());
        line.getRestrictions().setOutgoingCalls(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_OUTGOING_CALLS)));
        line.getRestrictions()
                .setData(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DATA)));
        line.getRestrictions().setInternationalCalls(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_INTERNATIONA_CALLS)));
        line.getRestrictions().setPremiumInformationNumbers(UtilsEnum.instance
                .esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_PREMIUM_INFORMATION_NUMBERS)));
        line.getRestrictions().setOutgoingSms(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_OUTGOING_SMS)));
        line.getRestrictions().setIncomingSms(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_INCOMING_SMS)));

        line.getRestrictions().setDisableInternationalFordwarding(UtilsEnum.instance
                .esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DISABLE_INTERNATIONAL_FORDWARDING)));
        line.getRestrictions().setDisableGlobalRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DISABLE_GLOBAL_ROAMING)));
        line.getRestrictions().setDisableGlobalRoaming(UtilsEnum.instance
                .esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DISABLE_PREMIUM_ENTERTAINMENT_NUMBERS)));
        line.getRestrictions().setDisableGlobalRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DISABLE_PREMIUM_SMS)));

        line.getRestrictions().setZonesRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_ZONES_ROAMING)));
        line.getRestrictions().setDataRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_DATA_ROAMING)));
        line.getRestrictions().setVoiceRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_RESTRICTIONS_VOICE_ROAMING)));
    }

    private void setupMailbox(Line line, Map<Long, String> attributes) {
        line.setLanguage(attributes.getOrDefault(Constantes.Atributos.Telefonia.MOVIL_MAILBOX_LANG, Language.es.name()));
        line.setTimezone(Integer.parseInt(
                attributes.getOrDefault(Constantes.Atributos.Telefonia.MOVIL_MAILBOX_TZ, String.valueOf(AteneaTimeZone.PENINSULAR.value()))));
    }

    private void addAddtionalLine(SubscriberLine principalLine, AbonadosCCDTO subscriber) throws RuleException, ApiException {

        if (subscriber.getSubscribersChild() != null) {

            principalLine.setShared(new ArrayList<>());
            for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                ShareLine shareLine = new ShareLine();
                shareLine.setMsisdn(child.getTxtTerminal());
                configureOfferId(shareLine, child.getPaquete().getId(), subscriber.getServicios());

                Map<Long, String> childAttributes = child.getAttributeMap();
                shareLine.setIccid(childAttributes.get(Constantes.Atributos.Telefonia.MOVIL_ICCID));

                setupPortability(shareLine, childAttributes);
                setupRestrictions(shareLine, childAttributes);
                setupMailbox(shareLine, childAttributes);
                setupLmits(shareLine, childAttributes);

                principalLine.getShared().add(shareLine);
            }
        }
    }

    private void setupLmits(Line line, Map<Long, String> attributes) {

        line.setLimits(new Limits());

        line.getLimits().setSendSmsBehavior(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.Atributos.Telefonia.MOVIL_LIMITS_SMS_BEHAVIOR)));

        String limitValue = attributes.get(Constantes.Atributos.Telefonia.MOVIL_LIMITS_BILLSHOCK_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setBillshockLimit(Integer.parseInt(limitValue));

        limitValue = attributes.get(Constantes.Atributos.Telefonia.MOVIL_LIMITS_CONSUMPTION_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setConsumptionLimit(Integer.parseInt(limitValue));

        limitValue = attributes.get(Constantes.Atributos.Telefonia.MOVIL_LIMITS_SHARE_CONSUMPTION_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setSharedConsumptionLimit(Double.parseDouble(StringUtils.replace(limitValue, ",", ".")));

    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public void setServiciosAteneaPRBusiness(IServiciosAteneaPRBusiness serviciosAteneaPRBusiness) {
        this.serviciosAteneaPRBusiness = serviciosAteneaPRBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public void setDoAteneaRetryRequest(IDoAteneaRetryRequest doAteneaRetryRequest) {
        this.doAteneaRetryRequest = doAteneaRetryRequest;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public static void setLogger(Logger logger) {
        RetryCreateLineAteneaBusiness.logger = logger;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
