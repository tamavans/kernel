package es.gossan.kernel.app.mk.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesIndTipoRefEnum;
import es.gossan.common.dto.app.mk.comercial.CuadranteDescuentoIndTipoUmbralEnum;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CuadrantesDescuentoMKBusiness
        extends AdapterBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper>
        implements ICuadrantesDescuentoMKBusiness {

    private static final long serialVersionUID = -2097093800543971471L;

    private IRegCuadranteDescuentoMKBusiness regCuadranteDescuentoMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void afterCreate(CuadrantesDescuentoMKDTO dto, CuadrantesDescuentoMKDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        try {
            if (dto.getRegCuadrantes() != null && !dto.getRegCuadrantes().isEmpty()) {
                for (RegCuadranteDescuentoMKDTO item : dto.getRegCuadrantes()) {
                    item.setCuadrante(dto);
                    regCuadranteDescuentoMKBusiness.create(item);
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException re) {
            dto.setId(null);
            throw re;
        }
    }

    @Override
    protected void beforeModify(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void afterModify(CuadrantesDescuentoMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        try {
            if (dto.getRegCuadrantes() != null && !dto.getRegCuadrantes().isEmpty()) {
                for (RegCuadranteDescuentoMKDTO item : dto.getRegCuadrantes()) {
                    item.setCuadrante(dto);
                    regCuadranteDescuentoMKBusiness.modify(item);
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException | ApiException re) {
            dto.setId(null);
            throw re;
        }
    }

    @Override
    public List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerPaqueteCuadrante(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    @Override
    public List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerAgrupacionCuadrante(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws BusinessException {
        if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().eliminarPorServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validate(CuadrantesDescuentoMKDTO dto) throws RuleException {
        if (dto.getIndNatural() == null)
            dto.setIndNatural(0);

        if (dto.getIndTipoRef() == null)
            dto.setIndTipoRef(AgrupacionesIndTipoRefEnum.CLIENTES);

        if (dto.getIndTipoUmbral() == null)
            dto.setIndTipoUmbral(CuadranteDescuentoIndTipoUmbralEnum.MONTO);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_CUADRANTES_DESCUENTO_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_CUADRANTES_DESCUENTO_FIELD_NAME);

        if (dto.getIndTipoRef() == AgrupacionesIndTipoRefEnum.PAQUETES) {
            if (dto.getServicio() == null || dto.getServicio().getId() == null)
                throw new RuleException(ClassIdEnum.CLASS_CUADRANTES_DESCUENTO_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_CUADRANTES_DESCUENTO_FIELD_SERVICIO);
        } else {
            if (dto.getConcepto() == null || dto.getConcepto().getId() == null)
                throw new RuleException(ClassIdEnum.CLASS_CUADRANTES_DESCUENTO_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_CUADRANTES_DESCUENTO_FIELD_CONCEPTO);
        }

        if (dto.getFecDesde() == null)
            throw new RuleException(ClassIdEnum.CLASS_CUADRANTES_DESCUENTO_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_CUADRANTES_DESCUENTO_FIELD_FECDESDE);
    }

    public void setRegCuadranteDescuentoMKBusiness(IRegCuadranteDescuentoMKBusiness regCuadranteDescuentoMKBusiness) {
        this.regCuadranteDescuentoMKBusiness = regCuadranteDescuentoMKBusiness;
    }
}
