package es.gossan.kernel.app.st.personalizacion.acciones;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAccionesEntidades<E> {
    public void personalizar(E dto) throws RuleException, BusinessException, ApiException;
}
