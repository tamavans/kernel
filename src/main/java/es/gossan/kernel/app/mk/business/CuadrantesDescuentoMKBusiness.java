package es.gossan.kernel.app.mk.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CuadrantesDescuentoMKBusiness extends AdapterBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper>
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

        if (dto.getIndNatural() == null) {
            // IND_NATURAL NUMBER(1,0) No 0
            dto.setIndNatural(0);
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            // IND_TIPO_REF VARCHAR2(1 BYTE) No 'S'
            dto.setIndTipoRef("S");
        }

        if (StringUtils.isBlank(dto.getIndTipoUmbral())) {
            // IND_TIPO_UMBRAL VARCHAR2(1 BYTE) No 'M'
            dto.setIndTipoUmbral("M");
            // BUSINESS_CUADRANTE_VAL_TUMB
        }

        if (!"V".equalsIgnoreCase(dto.getIndTipoUmbral()) && !"M".equalsIgnoreCase(dto.getIndTipoUmbral())) {
            // business exception por ser un valor que
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_TUMB_VALORES));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_NOMBRE));
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_SERVICIO));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_FEC_DESDE));
        }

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

        if (dto.getIndNatural() == null) {
            // IND_NATURAL NUMBER(1,0) No 0
            dto.setIndNatural(0);
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            // IND_TIPO_REF VARCHAR2(1 BYTE) No 'S'
            dto.setIndTipoRef("S");
        }

        if (StringUtils.isBlank(dto.getIndTipoUmbral())) {
            // IND_TIPO_UMBRAL VARCHAR2(1 BYTE) No 'M'
            dto.setIndTipoUmbral("M");
            // BUSINESS_CUADRANTE_VAL_TUMB
        }

        if (!"V".equalsIgnoreCase(dto.getIndTipoUmbral()) && !"M".equalsIgnoreCase(dto.getIndTipoUmbral())) {
            // business exception por ser un valor que
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_TUMB_VALORES));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_NOMBRE));
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_SERVICIO));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CUADRANTE_VAL_FEC_DESDE));
        }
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

    public void setRegCuadranteDescuentoMKBusiness(IRegCuadranteDescuentoMKBusiness regCuadranteDescuentoMKBusiness) {
        this.regCuadranteDescuentoMKBusiness = regCuadranteDescuentoMKBusiness;
    }
}
