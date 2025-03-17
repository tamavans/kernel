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
     * Devuelve las comunicaciones pendientes de comunicar de una empresa.
     * 
     * @return Lista de comunicaciones a comunicar de una empresa.
     */
    List<ComunicacionVFDTO> forComunicar(ComunicacionVFCriteriaDTO criteria) throws BusinessException, RuleException, ApiException;

    /**
     * Devuelve las comunicaciones pendientes de procesar de una empresa.
     * 
     * @return Lista de comunicaciones pendientes de procesar de una empresa.
     */
    List<ComunicacionVFDTO> forProcesarRespuesta(ComunicacionVFCriteriaDTO criteria) throws BusinessException, RuleException, ApiException;

}