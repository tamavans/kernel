package es.gossan.kernel.app.st.personalizacion.acciones.abonados;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.STTipoAccionEnum;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PromecomAccionBajaAbonado extends BasicAccionBajaAbonado {

    private ICarteraCOBusiness carteraCOBusiness;

    public PromecomAccionBajaAbonado() {
    }

    @Override
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.realizarAccion(dto);
        Double d = carteraCOBusiness.deudaTotalCliente(CarteraCODTO.builder().codCliente(dto.getCliente().getId()).build());
        super.realizarAccionGenerica(dto, d != null && d.doubleValue() > 0 ? STTipoAccionEnum.BAJA_CON_DEUDA : STTipoAccionEnum.BAJA_SIN_DEUDA);
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }
}
