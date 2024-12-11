package es.gossan.kernel.app.st.personalizacion.validaciones.abonado;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("genericoValidarAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoImpl implements ValidarEntidades<AbonadosCCDTO> {

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
