package es.gossan.kernel.app.co.cajas.business;

import es.gossan.kernel.app.co.cajas.mapper.CajasCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICajasCOBusiness extends IBasicBusiness<CajasCODTO, CajasCOMapper> {

    boolean operacionesEnCurso(CajasCODTO dto) throws BusinessException;

    CajasCODTO cajaActiva() throws BusinessException, RuleException, ApiException;

    boolean bloquearCaja(Long codCaja);

    void liberarCaja(Long codCaja);

    boolean estaBloqueada(Long codCaja);
}