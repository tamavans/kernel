package es.gossan.kernel.app.it.avatel.atenea;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsOperacionEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.ge.MotivosOperEnum;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.MsisdnObject;
import es.gossan.it.atenea.model.TransactionIdObject;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class)
public class ActionAteneaSubscriberBusiness implements IActionAteneaSubscriberBusiness {

    private static final long serialVersionUID = -6173226176675365271L;

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private ICreateAteneaFactory createAteneaFactory;
    private IUtilsMessages utilsMessages;

    @Override
    public void cancelNewLine(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadoAtributoCCDTO orderId = getOrder(subscriber);

        if (subscriber.getCodAbonadoPadre() != null) {

            AbonadosCCDTO subscriberFather = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
            if (UtilsEnum.instance.esTelefonoMovil(subscriberFather.getTxtTerminal())) {

                AbonadoAtributoCCDTO fatherOrderId = getOrder(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                if (fatherOrderId != null && StringUtils.isNotBlank(fatherOrderId.getValue()) && fatherOrderId.getValue().equals(orderId.getValue())
                        && subscriberFather.getFecInstalacion() == null) {
                    subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                }
            }
        }
        checkDismiss(subscriber, orderId.getValue());
        dismissSubscriber(subscriber);

        try {
            ateneaService.createDismissLineService().cancelNewLine(new TransactionIdObject(orderId.getValue()));
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    private void checkDismiss(AbonadosCCDTO subscriber, String orderId) throws BusinessException, RuleException, ApiException {
        List<AbonadosCCDTO> list = abonadosCCBusiness.getChilds(subscriber);
        if (list != null && !list.isEmpty()) {
            AbonadoAtributoCCDTO childOrderId = null;
            for (AbonadosCCDTO child : list) {
                if (child.getFecBaja() == null) {
                    childOrderId = getOrder(child);
                    if (childOrderId == null || StringUtils.isBlank(childOrderId.getValue()) || !childOrderId.getValue().equals(orderId)) {
                        throw new RuleException(
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_CANCELAR_CON_HIJOS, child.getTxtTerminal()));
                    }
                }
            }
        }
    }

    private AteneaServiceFactory getAteneaService(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
        return service.get();
    }

    private AbonadoAtributoCCDTO getOrder(AbonadosCCDTO subscriber) throws BusinessException, RuleException, ApiException {
        return abonadoAtributoCCBusiness.findById(
                new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()), new AtributosDTO(Constantes.ATRIBUTO_MOVIL_ORDEN_ID)), false);
    }

    private void dismissSubscriber(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {

        AbonadosCCDTO abn = new AbonadosCCDTO();
        abn.setId(subscriber.getId());
        abn.setFecBaja(UtilsEnum.instance.limpiarFecha(new Date()));
        abn.setFecDesde(subscriber.getFecDesde());
        abn.setFecInstalacion(subscriber.getFecInstalacion());

        abn.setTxtTerminal(subscriber.getTxtTerminal());
        abn.setPaquete(subscriber.getPaquete());
        abn.setPlanTarifario(subscriber.getPlanTarifario());
        abn.setCliente(subscriber.getCliente());
        abn.setAbonadoObs(new AbonadoObsCCDTO());
        abn.getAbonadoObs().setAbonado(abn);

        abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
        abn.getAbonadoObs().getMotivo().setId(1l);
        abn.getAbonadoObs().getMotivo().setCodOperacion(MotivosOperEnum.BAJA_ABONADO.getValue());
        abn.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.BAJA);

        abn.getAbonadoObs().setTxtObservacion("Cancelar");

        abn.setPropagateMQ(false);
        abonadosCCBusiness.bajaAbonado(abn);
    }

    @Override
    public void cancelPortability(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadoAtributoCCDTO orderId = getOrder(subscriber);

        if (subscriber.getCodAbonadoPadre() != null) {

            AbonadosCCDTO subscriberFather = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
            if (UtilsEnum.instance.esTelefonoMovil(subscriberFather.getTxtTerminal())) {

                AbonadoAtributoCCDTO fatherOrderId = getOrder(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                if (fatherOrderId != null && StringUtils.isNotBlank(fatherOrderId.getValue()) && fatherOrderId.getValue().equals(orderId.getValue())
                        && subscriberFather.getFecInstalacion() == null) {
                    subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                }
            }
        }

        checkDismiss(subscriber, orderId.getValue());

        dismissSubscriber(subscriber);

        try {
            ateneaService.createDismissLineService().cancelPortability(new MsisdnObject(subscriber.getTxtTerminal()));
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }

    }

    @Override
    public void lockNonPayment(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadosCCDTO updateSubscriber = new AbonadosCCDTO(subscriber.getId());
        updateSubscriber.setLockStatus(AbonadoLockStatus.NO_PAYMENT.getValue());
        abonadosCCBusiness.lockStatus(updateSubscriber);

        try {
            ateneaService.createServicesLineService().lockNonPayment(subscriber.getTxtTerminal());
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    @Override
    public void lockLost(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadosCCDTO updateSubscriber = new AbonadosCCDTO(subscriber.getId());
        updateSubscriber.setLockStatus(AbonadoLockStatus.LOST_PHONE.getValue());
        abonadosCCBusiness.lockStatus(updateSubscriber);

        try {
            ateneaService.createServicesLineService().lockLost(subscriber.getTxtTerminal());
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    @Override
    public void unLockStatus(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        AteneaServiceFactory ateneaService = getAteneaService(subscriber);
        abonadosCCBusiness.unLockStatus(new AbonadosCCDTO(subscriber.getId()));

        try {
            if (subscriber.getLockStatus() != null && subscriber.getLockStatus().intValue() == AbonadoLockStatus.NO_PAYMENT.getValue()) {
                ateneaService.createServicesLineService().unlockNonPayment(subscriber.getTxtTerminal());
            } else {
                ateneaService.createServicesLineService().unLockLost(subscriber.getTxtTerminal());
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }

    }

    @Override
    public void cancelMigration(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        abonadosCCBusiness.unLockStatus(new AbonadosCCDTO(subscriber.getId()));

        try {
            String msisdn = subscriber.getTxtTerminal();
            if (StringUtils.isBlank(msisdn)) {
                AbonadosCCDTO subscriberEntity = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(subscriber.getId()));
                msisdn = subscriberEntity.getTxtTerminal();
            }
            Optional<String> transaction = ateneaService.createServicesLineService().hasActiveTransactionOrIsActive(msisdn);
            if (transaction.isPresent()) {
                ateneaService.createDismissLineService().cancelPortability(new MsisdnObject(msisdn));
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }

    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
