package es.gossan.kernel.app.st.personalizacion.acciones.abonados;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.instalacion.acciones.AccionEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionGenericaAbonado implements AccionEntidades<AbonadosCCDTO> {

    @Override
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
    }

}
