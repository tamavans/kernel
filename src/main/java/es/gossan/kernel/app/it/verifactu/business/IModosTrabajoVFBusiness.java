package es.gossan.kernel.app.it.verifactu.business;

import java.util.Date;

import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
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
     * @param empresa
     *            Empresa para que queremos conocer el modo de trabajo de VeriFactu.
     * 
     * @param date
     *            Fecha para la que queremos conocer el modo de trabajo de VeriFactu.
     * 
     * @return - Modo de trabajo de VeriFactu para la fecha indicada.<br>
     *         - <code>null</code> si no existe ningún modo configurado para la fecha indicada.
     */
    @Nullable
    ModoTrabajoVFEnum modoTrabajoParaFecha(EmpresaBIDTO empresa, Date date) throws BusinessException, RuleException, ApiException;

    /**
     * Última fecha en la que el sistema informático actuará como «VERI*FACTU». Después de la misma, el sistema dejará de funcionar como «VERI*FACTU».
     * Este campo forma parte del detalle de las circunstancias de generación de los registros de facturación actuales y futuros. A rellenar sólo en
     * los casos de remisión voluntaria «VERI*FACTU» ante una futura renuncia a continuar con las remisiones voluntarias «VERI*FACTU».
     * 
     * @return Fecha final de remisión voluntaria, es decir, pasa de trabajar de modo Verifactu a modo NO Verifactu.
     */
    @Nullable
    Date nextFechaFinRemisionVoluntaria() throws BusinessException, RuleException, ApiException;

}