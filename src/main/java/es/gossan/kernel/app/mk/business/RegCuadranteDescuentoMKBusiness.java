package es.gossan.kernel.app.mk.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoIndTipoDescuentoEnum;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.RegCuadranteDescuentoMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RegCuadranteDescuentoMKBusiness extends AdapterBasicBusiness<RegCuadranteDescuentoMKDTO, RegCuadranteDescuentoMKMapper>
        implements IRegCuadranteDescuentoMKBusiness {

    private static final long serialVersionUID = 2038243481168596097L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void afterCreate(RegCuadranteDescuentoMKDTO dto, RegCuadranteDescuentoMKDTO created)
            throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getCodLinea() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getCuadrante() == null || dto.getCuadrante().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getIndTipoDescuento() == null || (dto.getIndTipoDescuento() != RegCuadranteDescuentoIndTipoDescuentoEnum.MONTO)
                && dto.getIndTipoDescuento() != RegCuadranteDescuentoIndTipoDescuentoEnum.PORCENTAJE) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getImpDescuento() == null || dto.getImpDescuento().doubleValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    @Override
    protected void beforeModify(RegCuadranteDescuentoMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }
}