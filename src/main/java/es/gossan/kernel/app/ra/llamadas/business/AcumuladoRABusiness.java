package es.gossan.kernel.app.ra.llamadas.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.AcumuladoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AcumuladoRABusiness extends AdapterBasicBusiness<AcumuladoRADTO, AcumuladoRAMapper> implements IAcumuladoRABusiness {

    private static final long serialVersionUID = 1421870026374269475L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void cambiarAbonadoCliente(AcumuladoRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}