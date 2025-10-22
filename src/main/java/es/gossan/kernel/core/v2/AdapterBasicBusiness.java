package es.gossan.kernel.core.v2;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

/**
 * Clase abstracta que extiende {@link BasicBusiness} y proporciona una implementación base para operaciones de negocio con validaciones de seguridad
 * y eventos antes/después de cada operación CRUD.
 *
 * @param <E>
 *            Tipo del DTO de entrada
 * @param <F>
 *            Tipo del DTO de filtro
 * @param <D>
 *            Tipo del mapeador de datos
 */
public abstract class AdapterBasicBusiness<E extends BasicDTO, F extends BasicDTO, D extends BaseMapperInterface<E, F>>
        extends BasicBusiness<E, F, D> {

    /** Utilidad para manejo de mensajes */
    @Autowired(required = true)
    protected transient IUtilsMessages utilsMessages;

    private static final long serialVersionUID = -2927415315100850308L;
    protected static final String ID = "id";

    /**
     * Constructor protegido para evitar instanciación directa.
     */
    protected AdapterBasicBusiness() {
    }

    // Métodos de seguridad para operaciones CRUD

    @Override
    protected void securityCreate(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void securityDelete(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityModify(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindAll() throws RuleException, BusinessException {
    }

    @Override
    protected void securityFind(F dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindId(E dto) throws RuleException, BusinessException {
    }

    // Métodos de eventos antes y después de operaciones CRUD

    @Override
    protected void beforeCreate(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
    }

    @Override
    protected void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeDelete(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);
    }

    @Override
    protected void afterDelete(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeModify(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);
    }

    @Override
    protected void afterModify(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeFindById(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);
    }

    @Override
    protected void afterFindById(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeFindAll() throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindAll(List<E> list) throws RuleException, BusinessException {
    }

    @Override
    protected void beforeFind(F dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
    }

    @Override
    protected void afterFind(List<E> list, F criterial) throws RuleException, BusinessException {
    }

}
