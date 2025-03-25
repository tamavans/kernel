package es.gossan.kernel.app.st.personalizacion.validaciones.abonado;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.st.personalizacion.validaciones.IValidarEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoEmpty implements IValidarEntidades<AbonadosCCDTO> {

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
