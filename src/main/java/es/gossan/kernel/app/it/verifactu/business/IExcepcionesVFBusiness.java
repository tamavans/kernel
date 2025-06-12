package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface IExcepcionesVFBusiness extends IBasicBusiness<ExcepcionVFDTO, ExcepcionVFCriteriaDTO> {

    /**
     * Crea o modifica una excepción de un tipo y empresa.<br>
     * <br>
     * Si no existe una excepción en estado no resuelta crea una nueva excepción.<br>
     * Si existe una excepción en estado no resuelta la modifica y aumenta en una unidad el número de ocurrencias.
     */
    void persistir(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * Da por resuelta una excepción de un tipo y empresa que está por resolver.
     */
    void rosolver(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * Indica si la serie esta bloqueada para operar con ella por existir activas excepciones bloqueantes.
     * 
     * @param throwException
     *            Establece si se lanza una excepción en el caso de estar la serie bloqueada.
     * 
     * @return - <code>true</code> si la serie está bloqueada. <br>
     *         - <code>false</code> si la serie no está bloqueda.
     */
    boolean serieBloqueada(NumSerieBIDTO numSerie, boolean throwException) throws BusinessException, RuleException, ApiException;

    void notificarExcepciones(List<ExcepcionVFTipoEnum> tipos) throws BusinessException;

    void marcarComoResuelta(ExcepcionVFDTO excepcionVF) throws BusinessException;

    void reenviarFacturas(ExcepcionVFDTO excepcion) throws BusinessException;

}