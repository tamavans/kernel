package es.gossan.kernel.app.sp.data.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesSPMapper;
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
public class AsignacionesSPBusiness extends AdapterBasicBusiness<AsignacionesSPDTO, AsignacionesSPMapper> implements IAsignacionesSPBusiness {

    private static final long serialVersionUID = 4362402005451501982L;

    public enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El técnico está en uso en el sistema de incidencias y no se puede eliminar.
         */
        ERROR_1001("1001", "El técnico está en uso en el sistema de incidencias y no se puede eliminar."), //
        /**
         * Description: La asignación indicada ya existe en el sistema.
         */
        ERROR_1002("1002", "La asignación indicada ya existe en el sistema."), //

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

    private static final String NAME = "name";
    private static final String COD_INCIDENCIA = "codincidencia";
    private static final String COD_SEQ = "codSeq";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateSP(dto);
    }

    @Override
    protected void beforeModify(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateSP(dto);
    }

    private void validateSP(AsignacionesSPDTO dto) throws BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);

        try {
            if (getDao().exists(dto) > 0) {
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1002);
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterDelete(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {

        super.afterDelete(dto);
        List<AsignacionesSPDTO> elist = null;

        try {

            if (getDao().asignadoAccionAsistente(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            if (getDao().asignadoIncidenciaAsistente(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            if (getDao().asignadoIncidencia(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            if (getDao().asignadoPlanIncidencia(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            if (getDao().asignadoGeoPosition(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            if (getDao().asignadoPaqueteIncidencia(dto) > 0)
                throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, ClassErrorEnum.ERROR_1001);

            // despues de eliminar actualizamos todos los registros que en los que era responsable y lo ponemos a null.
            elist = getDao().find(new AsignacionesSPDTO(null, null, null, dto.getId()));
            for (AsignacionesSPDTO item : elist) {
                item.setManager(new AsignacionesSPDTO());
                getDao().update(item);
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
    }

    @Override
    public List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws RuleException, BusinessException {
        List<AsignacionesSPDTO> list = null;

        try {
            list = getDao().getComboManager((criteria != null) ? criteria : new AsignacionesSPDTO());
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return list;
    }

    @Override
    public List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIncidencia() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, GenericErrorEnum.ERROR_0002, COD_INCIDENCIA);

        if (dto.getCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_ASIGNACIONES_SP_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

        try {
            return getDao().obtenerAsignacionesIncidencias(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
