package es.gossan.kernel.core.v2;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

/**
 * Clase base que implementa operaciones de negocio comunes sobre entidades DTO. Proporciona métodos genéricos para crear, modificar, eliminar y
 * buscar entidades en una base de datos mediante un {@link BaseMapperInterface}.
 *
 * @param <E>
 *            Tipo de DTO que representa la entidad principal.
 * @param <F>
 *            Tipo de DTO usado para criterios de búsqueda.
 * @param <D>
 *            Tipo de DAO que maneja la persistencia de la entidad.
 */
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public abstract class BasicBusiness<E extends BasicDTO, F extends BasicDTO, D extends BaseMapperInterface<E, F>>
        implements IBasicBusiness<E, F>, Serializable {

    private static final long serialVersionUID = -7225098987150947294L;

    /** DAO utilizado para realizar operaciones de persistencia. */
    private transient D dao;

    @Override
    public E create(E dto) throws BusinessException, RuleException, ApiException {
        E create = null;

        securityCreate(dto);
        beforeCreate(dto);

        try {
            create = doCreate(dto);
        } catch (BusinessInternalException e) {
            if (dto != null)
                dto.setId(null);

            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        afterCreate(dto, create);

        return create;
    }

    @Override
    public void delete(E dto) throws BusinessException, RuleException, ApiException {
        securityDelete(dto);
        beforeDelete(dto);

        try {
            doDelete(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        afterDelete(dto);
    }

    @Override
    public E modify(E dto) throws BusinessException, RuleException, ApiException {
        E modify = null;

        securityModify(dto);
        beforeModify(dto);

        try {
            modify = doModify(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        afterModify(dto);

        return modify;
    }

    /**
     * Modifica una entidad existente en el sistema.
     *
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @param oldDto
     *            DTO a modificar con los datos que existen en la base de datos.
     * @return La entidad actualizada.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected E modify(E dto, E oldDto) throws BusinessException, RuleException, ApiException {
        E modify = null;

        securityModify(dto, oldDto);
        beforeModify(dto, oldDto);

        try {
            modify = doModify(dto, oldDto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        afterModify(dto, oldDto);

        return modify;
    }

    @Override
    public E findById(E dto) throws BusinessException, RuleException, ApiException {
        return findById(dto, true);
    }

    @Override
    public E findById(E dto, boolean throwExceptionWhenResponseIsEmpty) throws BusinessException, RuleException, ApiException {
        E find = null;

        beforeFindById(dto);

        try {
            find = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (throwExceptionWhenResponseIsEmpty && find == null)
            throw new ApiException(ClassIdEnum.CLASS_0000, GenericErrorEnum.ERROR_0004, dto.getClass().getSimpleName() + "=" + dto.getId());

        securityFindId(find);
        afterFindById(find);

        return find;
    }

    @Override
    public List<E> findAll() throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFindAll();
        beforeFindAll();

        try {
            find = doFindAll();
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        afterFindAll(find);

        return find;
    }

    @Override
    public List<E> find(F dto) throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFind(dto);
        beforeFind(dto);

        try {
            find = doFind(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        afterFind(find, dto);

        return find;
    }

    /**
     * Crea un nuevo objeto en la base de datos.
     * 
     * @param dto
     *            DTO a crear.
     * @return La entidad creada con sus valores actualizados (por ejemplo, su identificador).
     */
    protected E doCreate(E dto) throws BusinessInternalException {
        try {
            dao.save(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return dto;
    }

    /**
     * Elimina un objeto de la base de datos.
     * 
     * @param dto
     *            DTO a eliminar, obligatorio informar el id.
     */
    protected void doDelete(E dto) throws BusinessInternalException {
        try {
            dao.delete(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
    }

    /**
     * Modifica un objeto existente en la base de datos.
     * 
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     */
    protected E doModify(E dto) throws BusinessInternalException {
        try {
            dao.update(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return dto;
    }

    /**
     * Realiza la modificación de una entidad en la base de datos.
     * 
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @param oldDto
     *            DTO a modificar con los datos que existen en la base de datos.
     */
    protected E doModify(E dto, E oldDto) throws BusinessInternalException {
        return doModify(dto);
    }

    /**
     * Busca un objeto por su identificador.
     * 
     * @param dto
     *            DTO a buscar, obligatorio informar el id.
     * @return El objeto correspondiente si se encuentra en la base de datos, null en caso contario
     */
    protected E doFindById(E dto) throws BusinessInternalException {
        try {
            return dao.getById(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
    }

    /**
     * Obtiene todos los registros de la base de datos.
     * 
     * @return Lista de todos los objetos disponibles.
     */
    protected List<E> doFindAll() throws BusinessInternalException {
        List<E> find = null;
        try {
            find = dao.getAll();
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return find;
    }

    /**
     * Obtiene una lista de entidades según un criterio de búsqueda.
     * 
     * @return Lista de entidades que coinciden con los criterios.
     */
    protected List<E> doFind(F criteria) throws BusinessInternalException {
        List<E> find = null;
        try {
            find = dao.find(criteria);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return find;
    }

    /**
     * Validaciones de seguridad antes de la creación de un registro.
     * 
     * @param dto
     *            DTO a crear.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected abstract void securityCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Validaciones de seguridad antes de la eliminación de un registro.
     * 
     * @param dto
     *            DTO a eliminar, obligatorio informar el id.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void securityDelete(E dto) throws RuleException, BusinessException;

    /**
     * Validaciones de seguridad antes de la modificación de un registro.
     * 
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void securityModify(E dto) throws RuleException, BusinessException;

    /**
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @param oldDto
     *            DTO a modificar con los datos que existen en la base de datos.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected void securityModify(E dto, E oldDto) throws RuleException, BusinessException {
        securityModify(dto);
    }

    /**
     * Validaciones de seguridad antes de consultar todos los registros.
     * 
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void securityFindAll() throws RuleException, BusinessException;

    /**
     * Validaciones de seguridad antes de buscar registros con filtros.
     * 
     * @param dto
     *            DTO con los criterios de búsqueda.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void securityFind(F dto) throws RuleException, BusinessException;

    /**
     * Validaciones de seguridad antes de buscar un registro por ID.
     * 
     * @param dto
     *            DTO con el ID del registro a buscar.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void securityFindId(E dto) throws RuleException, BusinessException;

    /**
     * Operación antes de la creación de un registro.
     *
     * @param dto
     *            DTO a crear.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si el DTO es nulo.
     */
    protected abstract void beforeCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación después de la creación de un registro.
     *
     * @param dto
     *            DTO original.
     * @param created
     *            DTO creado.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected abstract void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException;

    /**
     * Operación antes de la eliminación de un registro.
     *
     * @param dto
     *            DTO a eliminar, obligatorio informar el id.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si el DTO es nulo.
     */
    protected abstract void beforeDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación después de la eliminación de un registro.
     *
     * @param dto
     *            DTO eliminado.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected abstract void afterDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación antes de modificar un registro.
     *
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si el DTO es nulo.
     * @throws ApiException
     *             Si el ID no está presente.
     */
    protected abstract void beforeModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @param oldDto
     *            DTO a modificar con los datos que existen en la base de datos.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected void beforeModify(E dto, E oldDto) throws RuleException, BusinessException, ApiException {
        beforeModify(dto);
    }

    /**
     * Operación después de modificar un registro.
     *
     * @param dto
     *            DTO modificado.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected abstract void afterModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * @param dto
     *            DTO modificado.
     * @param oldDto
     *            DTO a modificar con los datos que existían en la base de datos.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected void afterModify(E dto, E oldDto) throws RuleException, BusinessException, ApiException {
        afterModify(dto);
    }

    /**
     * Operación antes de buscar un registro por ID.
     *
     * @param dto
     *            DTO con el ID del registro a buscar.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si el DTO es nulo.
     * @throws ApiException
     *             Si el ID no está presente.
     */
    protected abstract void beforeFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación después de buscar un registro por ID.
     *
     * @param dto
     *            DTO encontrado.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    protected abstract void afterFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación antes de obtener todos los registros.
     * 
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void beforeFindAll() throws RuleException, BusinessException;

    /**
     * Operación después de obtener todos los registros.
     *
     * @param dto
     *            Lista de registros obtenidos.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void afterFindAll(List<E> dto) throws RuleException, BusinessException;

    /**
     * Operación antes de realizar una búsqueda con filtros.
     *
     * @param dto
     *            DTO con los criterios de búsqueda.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si el DTO es nulo.
     */
    protected abstract void beforeFind(F dto) throws RuleException, BusinessException, ApiException;

    /**
     * Operación después de realizar una búsqueda con filtros.
     *
     * @param list
     *            Lista de resultados obtenidos.
     * @param criterial
     *            DTO con los criterios de búsqueda.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     */
    protected abstract void afterFind(List<E> list, F criterial) throws RuleException, BusinessException;

    /**
     * Obtiene el DAO asociado a esta clase.
     */
    public D getDao() {
        return dao;
    }

    /**
     * Establece el DAO para esta clase.
     */
    public void setDao(D dao) {
        this.dao = dao;
    }

    /**
     * Maneja errores específicos de Oracle y lanza una {@link RuleException} si corresponde.
     */
    private void errOracle(BusinessInternalException e) throws RuleException {
        String messageErrOracle = null;
        String numberErrOracle = null;

        int indexOfFirstORA = StringUtils.indexOfIgnoreCase(e.getMessage(), "ORA-");
        if (indexOfFirstORA >= 0) {
            int indexOfDoublePoint = StringUtils.indexOfIgnoreCase(e.getMessage(), ":", indexOfFirstORA);
            if (indexOfDoublePoint > 0) {

                numberErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfFirstORA + 4, indexOfDoublePoint));

                int indexOfSecondORA = StringUtils.indexOfIgnoreCase(e.getMessage(), "ORA-", indexOfDoublePoint);
                if (indexOfSecondORA >= 0) {
                    messageErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfDoublePoint + 1, indexOfSecondORA));
                } else {
                    messageErrOracle = StringUtils.trim(StringUtils.substring(e.getMessage(), indexOfDoublePoint + 1));
                }
            } else {
                messageErrOracle = e.getMessage();
            }

            if (messageErrOracle != null //
                    && numberErrOracle != null //
                    && StringUtils.isNumeric(numberErrOracle) //
                    && Integer.parseInt(numberErrOracle) > 20000) {
                throw new RuleException(messageErrOracle, e);
            }
        }
    }
}
