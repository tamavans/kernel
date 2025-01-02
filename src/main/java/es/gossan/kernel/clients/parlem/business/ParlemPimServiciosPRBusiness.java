package es.gossan.kernel.clients.parlem.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.clients.parlem.dto.ParlemPimServiciosPRDTO;
import es.gossan.kernel.clients.parlem.mapper.ParlemPimServiciosPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import jakarta.annotation.PostConstruct;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemPimServiciosPRBusiness extends AdapterBasicBusiness<ParlemPimServiciosPRDTO, ParlemPimServiciosPRMapper>
        implements IParlemPimServiciosPRBusiness {

    private static final long serialVersionUID = 6551983985282663077L;

    @PostConstruct
    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

}
