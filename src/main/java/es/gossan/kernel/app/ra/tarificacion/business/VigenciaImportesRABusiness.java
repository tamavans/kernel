package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.Date;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;
import es.gossan.kernel.app.ra.tarificacion.mapper.VigenciaImportesRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VigenciaImportesRABusiness extends AdapterBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper>
        implements IVigenciaImportesRABusiness {

    private static final long serialVersionUID = 7136926451695933152L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public Date findExportar(VigenciaImportesRADTO dto) throws BusinessException {
        Date fecha = null;
        try {
            fecha = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return fecha;
    }
}