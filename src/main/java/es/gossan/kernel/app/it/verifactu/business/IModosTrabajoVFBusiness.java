package es.gossan.kernel.app.it.verifactu.business;

import java.util.Date;

import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.kernel.app.it.verifactu.mapper.ModosTrabajoVFMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IModosTrabajoVFBusiness extends IBasicBusiness<ModoTrabajoVFDTO, ModosTrabajoVFMapper> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    ModoTrabajoVFDTO getLast(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    ModoTrabajoVFDTO getFirst(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Dada una fecha devuelve el modo de trabajo de VeriFactu.
     * 
     * @param date
     *            Fecha para la que queremos conocer el modo de trabajo de VeriFactu.
     * 
     * @return - Modo de trabajo de VeriFactu para la fecha indicada.<br>
     *         - <code>null</code> si no existe ningún modo configurado para la fecha indicada.
     */
    @Nullable
    ModoTrabajoVFEnum modoTrabajoParaFecha(Date date) throws BusinessException, RuleException, ApiException;

}