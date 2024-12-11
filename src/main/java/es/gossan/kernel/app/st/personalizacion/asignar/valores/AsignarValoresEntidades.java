package es.gossan.kernel.app.st.personalizacion.asignar.valores;

import org.springframework.stereotype.Component;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
public interface AsignarValoresEntidades<E> {
    public void asignarValores(E dto) throws RuleException, BusinessException, ApiException;
}
