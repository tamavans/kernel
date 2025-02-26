package es.gossan.kernel.app.it.avatel.atenea;

import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.it.atenea.service.line.CreateLineService;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class)
public class CreateSubscriberAteneaBusiness implements ICreateSubscriberAteneaBusiness {

    private static final long serialVersionUID = 1115790693625371939L;

    private ICreateAteneaFactory createAteneaFactory;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    protected IUtilsMessages utilsMessages;

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException, ApiException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        AbonadosCCDTO createSubscriber = null;
        if (subscriber.getId() == null) {
            createSubscriber = abonadosCCBusiness.create(subscriber);
        } else {
            createSubscriber = prepareMigrateSubscriber(subscriber);
            abonadosCCBusiness.updateMigraManual(createSubscriber);

            persistirAtributosMigracion(subscriber, createSubscriber);
        }
        ResponseTransaction transaction = sendAteneaLine(service.get().createCreateLineService(), ateneaLine);

        updateTransactionInfo(createSubscriber, transaction);
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException, ApiException {
        AbonadosCCDTO createSubscriber = prepareMigrateSubscriber(subscriber);
        abonadosCCBusiness.updateMigraManual(createSubscriber);
        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, orderId));

        persistirAtributosMigracion(subscriber, createSubscriber);
    }

    private void persistirAtributosMigracion(AbonadosCCDTO subscriber, AbonadosCCDTO createSubscriber)
            throws BusinessException, RuleException, ApiException {
        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_OFFER_ID,
                subscriber.getPaquete().getId().toString()));

        if (subscriber.getCodAbonadoPadre() != null) {
            abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_FATHER_ID,
                    String.valueOf(subscriber.getCodAbonadoPadre())));
        }

        if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
            StringBuilder serviceList = new StringBuilder();
            for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                serviceList.append(",").append(item.getServicio().getId());
            }
            abonadoAtributoCCBusiness.persistir(
                    new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_SERVICES_ID, serviceList.substring(1)));
        }
    }

    private AbonadosCCDTO prepareMigrateSubscriber(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AbonadosCCDTO prepareSubscriber = new AbonadosCCDTO(subscriber.getId());
        prepareSubscriber.setLockStatus(AbonadoLockStatus.MIGRATING.getValue());
        prepareSubscriber.setCodComercial(subscriber.getCodComercial());
        prepareSubscriber.setCodAbonadoPadre(subscriber.getCodAbonadoPadre());

        return prepareSubscriber;
    }

    private ResponseTransaction sendAteneaLine(CreateLineService ateneaCreateServiceLine, CreateSubscriberLine ateneaLine) throws RuleException {
        ResponseTransaction transaction = null;

        try {
            if (ateneaLine instanceof CreateLine) {
                transaction = ateneaCreateServiceLine.create((CreateLine) ateneaLine);
            } else {
                transaction = ateneaCreateServiceLine.createAdditionalLine((CreateAdditionalLine) ateneaLine);
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);

        }

        if ((transaction == null || StringUtils.isBlank(transaction.getTransactionId()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_AVAILABLE));
        }
        return transaction;
    }

    private void updateTransactionInfo(AbonadosCCDTO subscriber, ResponseTransaction transaction)
            throws BusinessException, RuleException, ApiException {

        String transactionId = transaction.getTransactionId();

        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(subscriber.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, transactionId));

        if (subscriber.getSubscribersChild() != null && !subscriber.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                child.addAttribute(Constantes.ATRIBUTO_MOVIL_ORDEN_ID, transactionId);
                abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(child.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, transactionId));
            }

        }
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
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

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
