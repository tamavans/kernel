package es.gossan.kernel.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignacionesUsuariosSPBusiness extends AdapterBasicBusiness<AsignacionesUsuariosSPDTO, AsignacionesUsuariosSPMapper>
        implements IAsignacionesUsuariosSPBusiness {

    private static final long serialVersionUID = -4882090645169676686L;

    public enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: La asignación indicada ya existe en el sistema.
         */
        ERROR_1001("1001", "La asignación técnico-usuario indicada ya existe en el sistema."), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

    }

    private static final String ASIGNACION = "asignacion";
    private static final String ASIGNACION_ID = "asignacion.id";
    private static final String USUARIO = "usuario";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AsignacionesUsuariosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getAsignacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getAsignacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, ASIGNACION_ID);

        if (dto.getUsuario() == null || StringUtils.isBlank(dto.getUsuario()))
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, USUARIO);

        try {
            if (getDao().exists(dto) > 0) {
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, ClassErrorEnum.ERROR_1001);
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(AsignacionesUsuariosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto.getAsignacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getAsignacion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, ASIGNACION_ID);

        if (dto.getUsuario() == null || StringUtils.isBlank(dto.getUsuario()))
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS, GenericErrorEnum.ERROR_0002, USUARIO);
    }
}
