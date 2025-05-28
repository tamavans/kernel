package es.gossan.kernel.app.it.avatel.atenea;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.ServicesLineService;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class)
public class DeleteAteneaSubscriberBusiness implements IDeleteAteneaSubscriberBusiness {

    private static final long serialVersionUID = 52418906719945482L;

    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private ICreateAteneaFactory createAteneaFactory;
    private IUtilsMessages utilsMessages;

    @Override
    public void delete(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        checkMSISDNAtenea(service.get().createServicesLineService(), subscriber.getTxtTerminal());

        abonadosCCBusiness.delete(subscriber);
    }

    private void checkMSISDNAtenea(ServicesLineService servicesLineService, String msisdn) throws RuleException {
        try {
            Optional<String> transaction = servicesLineService.hasActiveTransactionOrIsActive(msisdn);

            if (transaction.isPresent()) {
                throw new RuleException(String.format("Atenea: %s", transaction.get()));
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
