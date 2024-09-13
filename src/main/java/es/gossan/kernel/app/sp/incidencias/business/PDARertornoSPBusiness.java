package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.PDARertornoSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PDARertornoSPBusiness extends AdapterBasicBusiness<PDARertornoSPDTO, PDARertornoSPMapper> implements IPDARertornoSPBusiness {

    private static final long serialVersionUID = 755946425754151844L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null || dto.getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }

        try {
            return getDao().obtenerPDARetornoParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
    }
}