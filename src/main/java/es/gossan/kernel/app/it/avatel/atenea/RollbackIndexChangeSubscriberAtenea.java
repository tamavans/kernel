package es.gossan.kernel.app.it.avatel.atenea;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.kernel.app.pr.IProvisionStatus;
import es.gossan.kernel.system.lucene.business.ILuceneClientBusiness;

public class RollbackIndexChangeSubscriberAtenea implements IRollbackIndexChangeSubscriberAtenea {

    private IProvisionStatus provisionStatus;
    private ILuceneClientBusiness luceneClientBusiness;

    /*
     * TODO: Rollback Atenea Cambio de cliente: OJO! esto debería pertenecer a la capa de negocio de abonados, pero a su vez estar fuera de la
     * transacción, para ello se plantea para futuro la posibilidad de usar applicationEventPublisher.publishEvent / @TransactionalEventListener(phase
     * = TransactionPhase.AFTER_ROLLBACK)
     */

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void rollbackIndexlucene(long origenCliente, long destinoCliente) {
        if (provisionStatus.isActive(ProvisionEnum.ATENEA)) {
            luceneClientBusiness.updateDocument(new ClienteCCDTO(origenCliente));
            luceneClientBusiness.updateDocument(new ClienteCCDTO(destinoCliente));
        }
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    public void setLuceneClientBusiness(ILuceneClientBusiness luceneClientBusiness) {
        this.luceneClientBusiness = luceneClientBusiness;
    }
}
