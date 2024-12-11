package es.gossan.kernel.instalacion.acciones;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface AccionEntidades<E> {
    public void realizarAccion(E dto) throws RuleException, BusinessException, ApiException;
}
