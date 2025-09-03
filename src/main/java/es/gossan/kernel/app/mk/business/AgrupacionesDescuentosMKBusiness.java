package es.gossan.kernel.app.mk.business;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.kernel.app.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AgrupacionesDescuentosMKBusiness extends AdapterBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper>
        implements IAgrupacionesDescuentosMKBusiness {

    private static final long serialVersionUID = -7926549614605751780L;

    private static final String CUADRANTE_SELECTED = "cuadranteSelected";
    private static final String CUADRANTE_ID = "cuadrante.id";
    private static final String AGRUPACION_ID = "agrupacion.id";

    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AgrupacionesDescuentosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        initializeCreate(dto);

        validateCreate(dto);

        if (dto.getCuadrante().getId() == null)
            cuadrantesDescuentoMKBusiness.create(dto.getCuadrante());
    }

    private void initializeCreate(AgrupacionesDescuentosMKDTO dto) {
        initializeCreateModify(dto);
    }

    private void validateCreate(AgrupacionesDescuentosMKDTO dto) throws ApiException {
        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, AGRUPACION_ID);

        if (dto.getCuadrante() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, CUADRANTE_ID);
    }

    @Override
    public void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, AGRUPACION_ID);

        if (dto.getCuadranteSelected() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, CUADRANTE_SELECTED);

        try {
            getDao().desvincularCuadrantes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void persistir(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getCodSec() == null) {
            create(dto);
        } else {
            modify(dto);
        }
    }

    @Override
    protected void beforeFindById(AgrupacionesDescuentosMKDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, AGRUPACION_ID);

        if (dto.getCuadrante() == null || dto.getCuadrante().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, CUADRANTE_ID);

        if (dto.getCodSec() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, "codSec");
    }

    @Override
    protected void beforeModify(AgrupacionesDescuentosMKDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        initializeModify(dto);

        validateModify(dto);

        cuadrantesDescuentoMKBusiness.modify(dto.getCuadrante());
    }

    private void validateModify(AgrupacionesDescuentosMKDTO dto) throws ApiException {
        if (dto.getAgrupacion() == null || dto.getAgrupacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, AGRUPACION_ID);

        if (dto.getCuadrante() == null || dto.getCuadrante().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, CUADRANTE_ID);

        if (dto.getCodSec() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, "codSec");

        if (dto.getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, "fecDesde");
    }

    private void initializeModify(AgrupacionesDescuentosMKDTO dto) {
        initializeCreateModify(dto);
    }

    private void initializeCreateModify(AgrupacionesDescuentosMKDTO dto) {
        if (dto.getFecDesde() == null) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(Calendar.DAY_OF_YEAR, 1);
            dto.setFecDesde(gc.getTime());
        }

        if (Boolean.TRUE.equals(dto.getCuandoAplica())) {
            dto.setNumCiclosDesc(1l);
        } else {
            if (dto.getNumCiclosDesc() == null || dto.getNumCiclosDesc() <= 0)
                dto.setNumCiclosDesc(1l);
        }

        if (Boolean.TRUE.equals(dto.getTiempoAplicacion()))
            dto.setTiempoAplicacion(null);
    }

    @Override
    public AgrupacionesDescuentosMKDTO modify(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException, ApiException {
        return modify(dto, findById(dto));
    }

    @Override
    protected AgrupacionesDescuentosMKDTO doModify(AgrupacionesDescuentosMKDTO dto, AgrupacionesDescuentosMKDTO oldDto)
            throws BusinessInternalException {

        int compare = dto.getFecDesde().compareTo(oldDto.getFecDesde());

        if (compare < 0) {
            throw new ApiException(ClassIdEnum.CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS, GenericErrorEnum.ERROR_0011, "fecDesde", oldDto.getFecDesde());
        } else if (compare > 0) {
            oldDto.setFecHasta(dto.getFecDesde());

            super.doModify(oldDto, null);

            return create(dto);
        } else {
            return super.doModify(dto, oldDto);
        }
    }

    public void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }
}
