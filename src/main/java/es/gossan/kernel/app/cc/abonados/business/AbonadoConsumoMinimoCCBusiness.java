package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoConsumoMinimoCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoConsumoMinimoCCBusiness extends AdapterBasicBusiness<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper>
        implements IAbonadoConsumoMinimoCCBusiness {

    private static final long serialVersionUID = -5961579664404427638L;

    @Override
    public void init() {
        // No hacemos naada
    }

    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().obtenerVigente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}