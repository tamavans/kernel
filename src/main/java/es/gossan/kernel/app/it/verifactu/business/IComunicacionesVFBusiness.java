package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface IComunicacionesVFBusiness extends IBasicBusiness<ComunicacionVFDTO, ComunicacionVFCriteriaDTO> {

    /**
     * Devuelve las comunicaciones pendientes de comunicar.
     * 
     * @return Lista de comunicaciones a comunicar.
     */
    List<ComunicacionVFDTO> forComunicar() throws BusinessException, RuleException, ApiException;

}