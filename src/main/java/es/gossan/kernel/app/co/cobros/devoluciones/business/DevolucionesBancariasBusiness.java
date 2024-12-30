package es.gossan.kernel.app.co.cobros.devoluciones.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DevolucionesBancariasBusiness implements IDevolucionesBancariasBussines {

    private IDevolucionesBancarias componenteDevoluciones;

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        componenteDevoluciones.comprobarRequisitos(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRES_NEW)
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        return componenteDevoluciones.aplicarDevolucion(dto);
    }

    public void setComponenteDevoluciones(IDevolucionesBancarias componenteDevoluciones) {
        this.componenteDevoluciones = componenteDevoluciones;
    }
}
