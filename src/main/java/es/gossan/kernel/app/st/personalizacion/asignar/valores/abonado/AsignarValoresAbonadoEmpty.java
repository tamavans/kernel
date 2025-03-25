package es.gossan.kernel.app.st.personalizacion.asignar.valores.abonado;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.IAsignarValoresEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignarValoresAbonadoEmpty implements IAsignarValoresEntidades<AbonadosCCDTO> {

    @Override
    public void asignarValores(AbonadosCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
