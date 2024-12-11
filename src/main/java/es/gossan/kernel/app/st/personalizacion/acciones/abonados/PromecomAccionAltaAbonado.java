package es.gossan.kernel.app.st.personalizacion.acciones.abonados;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PromecomAccionAltaAbonado extends BasicAccionAltaAbonado {

    public PromecomAccionAltaAbonado() {
    }

}
