package es.gossan.kernel.app.it.avatel.atenea;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.ChangeCustomerLineService;
import es.gossan.it.atenea.service.line.ServicesLineService;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.ICambiarAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ChangeSubscriberAteneaBusiness implements IChangeSubscriberAteneaBusiness {

    private static final long serialVersionUID = -9087531114544966915L;

    private static final Logger logger = LoggerFactory.getLogger(ChangeSubscriberAteneaBusiness.class);

    private ICreateAteneaFactory createAteneaFactory;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IRollbackIndexChangeSubscriberAtenea rollbackIndexChangeSubscriberAtenea;
    private IClienteCCBusiness clienteCCBusiness;
    private IMailBusiness mailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness;
    private transient IUtilsMessages utilsMessages;

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FUNC_ACTIVE_ATENEA_CHANGE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            AbonadosCCDTO origenSubscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getId()));
            ClienteCCDTO destinoCustomer = clienteCCBusiness.findById(new ClienteCCDTO(subscriber.getCliente().getId()));
            ClienteCCDTO origenCustomer = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(origenSubscriber.getCliente().getId()));

            validarNoTienenMismoDominio(origenCustomer, destinoCustomer);

            List<AbonadosCCDTO> listChilds = abonadosCCBusiness.getChilds(new AbonadosCCDTO(origenSubscriber.getId()));

            Optional<AteneaServiceFactory> serviceFactory = createAteneaFactory
                    .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

            if (serviceFactory.isPresent()) {
                ChangeCustomerLineService ateneaLineChangeCustomerService = serviceFactory.get().createChangeCustomerLineService();
                ServicesLineService ateneaLineService = serviceFactory.get().createServicesLineService();

                validarNoHayTransaccionEnCursoParaLaOperacion(ateneaLineService, origenSubscriber, listChilds);

                cambiarAbonadosCCBusiness.cambiarAbonadoCliente(subscriber);

                changeAteneaSubscriber(ateneaLineChangeCustomerService, destinoCustomer, origenSubscriber, listChilds);

                enviarMailParaMovilNoAteneaEnMigracion(ateneaLineService, origenCustomer, destinoCustomer, origenSubscriber, listChilds);
            } else {
                cambiarAbonadosCCBusiness.cambiarAbonadoCliente(subscriber);
            }

        } else {
            cambiarAbonadosCCBusiness.cambiarAbonadoCliente(subscriber);
        }

    }

    private void validarNoTienenMismoDominio(ClienteCCDTO origen, ClienteCCDTO destino) throws RuleException {
        if (origen.getDomain() == null && destino.getDomain() != null
                || origen.getDomain() != null && !origen.getDomain().equals(destino.getDomain())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_CAMBIO_CLIENTE_DIFERENTES_DOMINIOS));
        }
    }

    private void validarNoHayTransaccionEnCursoParaLaOperacion(ServicesLineService ateneaService, AbonadosCCDTO subscriber,
            List<AbonadosCCDTO> childs) throws RuleException {

        validarTelefonoSinTransaccionEnCurso(ateneaService, subscriber);

        if (childs != null && !childs.isEmpty()) {
            for (AbonadosCCDTO item : childs) {
                validarTelefonoSinTransaccionEnCurso(ateneaService, item);
            }
        }

    }

    private void validarTelefonoSinTransaccionEnCurso(ServicesLineService ateneaService, AbonadosCCDTO subscriber) throws RuleException {
        if (esMovilSinProvisionAtenea(subscriber)) {
            try {
                Optional<String> transaction = ateneaService.hasActiveTransaction(subscriber.getTxtTerminal());
                if (transaction.isPresent()) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_CANCEL_ACTION_TX_IN_PROGRESS,
                            subscriber.getTxtTerminal()));
                }
            } catch (AteneaDataException e) {
                throw new RuleException(e, e.getMessage());
            }
        }
    }

    private void changeAteneaSubscriber(ChangeCustomerLineService ateneaLineChangeCustomerService, ClienteCCDTO destinoCustomer,
            AbonadosCCDTO origenSubscriber, List<AbonadosCCDTO> listChilds) throws RuleException {

        try {
            if (origenSubscriber.getCodProvision() != null && origenSubscriber.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                ateneaLineChangeCustomerService
                        .update(GetUpdateCustomerRequest.from.customer(destinoCustomer, Collections.singletonList(origenSubscriber)));
            } else {
                List<AbonadosCCDTO> updateLineCustomer = getAteneaListMSISDN(listChilds);
                if (!updateLineCustomer.isEmpty()) {
                    ateneaLineChangeCustomerService.update(GetUpdateCustomerRequest.from.customer(destinoCustomer, updateLineCustomer));
                }
            }
        } catch (AteneaDataException e) {
            rollbackIndexChangeSubscriberAtenea.rollbackIndexlucene(origenSubscriber.getCliente().getId(), destinoCustomer.getId());
            throw new RuleException(e, e.getMessage());
        }
    }

    private List<AbonadosCCDTO> getAteneaListMSISDN(List<AbonadosCCDTO> listChilds) {
        List<AbonadosCCDTO> data = new ArrayList<>(listChilds.size());
        for (AbonadosCCDTO item : listChilds) {
            if (item.getCodProvision() != null && item.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                data.add(item);
            }
        }
        return data;
    }

    private void enviarMailParaMovilNoAteneaEnMigracion(ServicesLineService ateneaService, ClienteCCDTO origenCustomer, ClienteCCDTO destinoCustomer,
            AbonadosCCDTO subscriber, List<AbonadosCCDTO> childs) {

        try {
            ParamGSDTO mailFrom = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MAIL);

            if (mailFrom != null && !StringUtils.isBlank(mailFrom.getValor())) {
                ParamGSDTO mailSubject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_SUBJECT);
                ParamGSDTO mailMessage = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MESSAGE);
                ParamGSDTO nombrePerfil = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_PERFIL);

                List<AbonadosCCDTO> list = new ArrayList<>(childs.size() + 1);
                list.add(subscriber);
                list.addAll(childs);

                StringBuilder txtTerminals = new StringBuilder();
                boolean isPendingToMigration = false;

                for (AbonadosCCDTO item : list) {
                    try {
                        if (esMovilSinProvisionAtenea(item) && ateneaService.isPendingToMigration(item.getTxtTerminal())) {
                            isPendingToMigration = true;
                            txtTerminals.append(", ").append(item.getTxtTerminal()).append("(").append(item.getId()).append(")");
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }

                if (isPendingToMigration) {
                    MailDTO mailConfig = new MailDTO();
                    mailConfig.setSubject(mailSubject.getValor());
                    mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(mailFrom.getValor())));
                    mailConfig.setTemplate(new FileDTO(Constantes.Mail.Templates.NotificacionGenerico.FILE));

                    Map<String, Object> data = new HashMap<>();
                    Map<String, String> values = new HashMap<>();

                    data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_TITLE, mailMessage.getValor());
                    data.put(Constantes.Mail.Templates.NotificacionGenerico.BODY_KEY_VALUES, values);

                    if (nombrePerfil != null && StringUtils.isNotBlank(nombrePerfil.getValor())) {
                        values.put("APPId: ", nombrePerfil.getValor());
                    }
                    values.put("Cliente origen: ", String.valueOf(origenCustomer.getId()));
                    values.put("Cliente destino: ", String.valueOf(destinoCustomer.getId()));
                    values.put("MSISDN Afectados: ", txtTerminals.substring(2));

                    mailConfig.setParamsTemplate(values);

                    try {
                        mailBusiness.configFromSystem();
                        mailBusiness.sendMailAsync(mailConfig);
                    } catch (MailGosException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private boolean esMovilSinProvisionAtenea(AbonadosCCDTO subscriber) {
        return UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal())
                && (subscriber.getCodProvision() == null || subscriber.getCodProvision().intValue() != ProvisionEnum.ATENEA.getValue());
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setRollbackIndexChangeSubscriberAtenea(IRollbackIndexChangeSubscriberAtenea rollbackIndexChangeSubscriberAtenea) {
        this.rollbackIndexChangeSubscriberAtenea = rollbackIndexChangeSubscriberAtenea;
    }

    public void setcambiarAbonadosCCBusiness(ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness) {
        this.cambiarAbonadosCCBusiness = cambiarAbonadosCCBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
