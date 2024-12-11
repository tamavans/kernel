package es.gossan.kernel.app.st.personalizacion.asignar.valores.abonado;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.AsignarValoresEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("genericoAsignarValoresAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignarValoresAbonadoImpl implements AsignarValoresEntidades<AbonadosCCDTO> {

    @Override
    public void asignarValores(AbonadosCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
