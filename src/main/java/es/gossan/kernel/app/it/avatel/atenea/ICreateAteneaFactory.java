package es.gossan.kernel.app.it.avatel.atenea;

import java.io.Serializable;
import java.util.Optional;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.it.atenea.AteneaServiceFactory;

public interface ICreateAteneaFactory extends Serializable {

    Optional<AteneaServiceFactory> getInstance(Optional<DomainDTO> domain) throws BusinessException;
}
