package es.gossan.kernel.app.it.verifactu.business;

import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.ExcepcionesVFMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IExcepcionesVFBusiness extends IBasicBusiness<ExcepcionVFDTO, ExcepcionesVFMapper> {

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

}