package es.gossan.kernel.app.st.personalizacion.validaciones;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IValidarEntidades<E> {
    public void validar(E dto) throws RuleException, BusinessException, ApiException;
}
