package es.gossan.kernel.app.sp.pda.business;

import java.util.Date;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GeoPositionPDASPBusiness extends AdapterBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> implements IGeoPositionPDASPBusiness {

    private static final long serialVersionUID = -1103257361063717421L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(GeoPositionPDASPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecFecha(new Date());
    }

    @Override
    public List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodTecnico() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().comboFecha(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException {
        try {
            return getDao().obtenerPosicionTecnicos();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}
