package es.gossan.kernel.app.mk.business;

import java.util.GregorianCalendar;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AgrupacionesDescuentosMKBusiness extends AdapterBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper>
        implements IAgrupacionesDescuentosMKBusiness {

    private static final long serialVersionUID = -7926549614605751780L;

    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AgrupacionesDescuentosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null || dto.getCuadrante() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getNumCiclosDesc() == null || dto.getNumCiclosDesc().longValue() <= 0) {
            dto.setNumCiclosDesc(1l);
        }

        if (dto.getCuadrante().getId() == null) {
            cuadrantesDescuentoMKBusiness.create(dto.getCuadrante());
        }
    }

    @Override
    public void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException {
        if (dto == null || dto.getCuadranteSelected() == null || dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().desvincularCuadrantes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void persistirRelacion(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null || dto.getCuadrante() == null || dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        // validaciones de la agrupacion-cuadrante y valores por defecto.

        if (dto.getFecDesde() == null) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(GregorianCalendar.DAY_OF_YEAR, 1);
            dto.setFecDesde(gc.getTime());
        }

        if (Boolean.TRUE.equals(dto.getCuandoAplica())) {
            dto.setNumCiclosDesc(1l);
        } else {
            if (dto.getNumCiclosDesc() == null || dto.getNumCiclosDesc().longValue() <= 0) {
                dto.setNumCiclosDesc(1l);
            }
        }

        if (Boolean.TRUE.equals(dto.getTiempoAplicacion())) {
            dto.setTiempoAplicacion(null);
        }

        // Acutalizar / Crear cuadrantes
        if (dto.getCuadrante().getId() == null) {
            cuadrantesDescuentoMKBusiness.create(dto.getCuadrante());
        } else {
            cuadrantesDescuentoMKBusiness.modify(dto.getCuadrante());
        }

        // Crear relación, si existe se incremnta el codsec.
        try {
            doCreate(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    public void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }
}
