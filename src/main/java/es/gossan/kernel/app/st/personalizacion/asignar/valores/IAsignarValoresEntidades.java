package es.gossan.kernel.app.st.personalizacion.asignar.valores;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAsignarValoresEntidades<E> {
    public void asignarValores(E dto) throws RuleException, BusinessException, ApiException;
}
