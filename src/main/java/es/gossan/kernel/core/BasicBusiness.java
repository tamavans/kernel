package es.gossan.kernel.core;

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
 * 
 * Contiene las operaciones de negocio comunes a toda la aplicación.
 * 
 * @author jmsanchezmartagon
 * 
 */
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public abstract class BasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> implements IBasicBusiness<E, DAO>, Serializable {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -7225098987150947294L;
    /**
     * interfaz de acceso a datos.
     */
    private DAO dao;

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
    @Override
    public List<E> findAll(E dto) throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFindAll(dto);
        beforeFindAll(dto);

        try {
            find = doFindAll();
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        afterFindAll(find);

        return find;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<E> find(E dto) throws BusinessException, RuleException, ApiException {
        List<E> find = null;

        securityFind(dto);
        dto = beforeFind(dto);

        try {
            find = doFind(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        afterFind(find, dto);

        return find;
    }

    /**
     * Realiza la insercion en bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     * @return devuelve el objeto insertado.
     */
    protected E doCreate(E dto) throws BusinessInternalException {
        try {
            this.dao.save(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return dto;
    }

    /**
     * Elimina el objeto de bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     */
    protected void doDelete(E dto) throws BusinessInternalException {
        try {
            this.dao.delete(dto);
        } catch (Exception ex) {
            throw new BusinessInternalException(ex.getMessage(), ex);
        }
    }

    /**
     * modificar el objeto en bbdd.
     * 
     * @param dto
     *            objeto de dominio.
     */
    protected E doModify(E dto) throws BusinessInternalException {
        try {
            this.dao.update(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return dto;
    }

    /**
     * @param dto
     * @param oldDto
     *            Versión anterior de dto.
     */
    protected E doModify(E dto, E oldDto) throws BusinessInternalException {
        return doModify(dto);
    }

    /**
     * busca el objeto de dominio por id.
     * 
     * @param dto
     *            objeto de dominio.
     */
    protected E doFindById(E dto) throws BusinessInternalException {
        try {
            return this.dao.getById(dto);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
    }

    /**
     * busca todos los objetos del dominio.
     * 
     * @return listado de elementos.
     */
    protected List<E> doFindAll() throws BusinessInternalException {
        List<E> find = null;
        try {
            find = this.dao.getAll();
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return find;
    }

    /**
     * busca todos los objetos del dominio que coinciden con el objeto sample
     * 
     * @return listado de elementos.
     */
    protected List<E> doFind(E criteria) throws BusinessInternalException {
        List<E> find = null;
        try {
            find = this.dao.find(criteria);
        } catch (GossanMapperException | DataAccessException | SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }
        return find;
    }

    /**
     * comprueba si el usuario tiene permisos para relizar la operación de alta.
     * 
     * @param dto
     *            objeto de dominio a persistir.
     */
    protected abstract void securityCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación eliminar.
     * 
     * @param dto
     *            objeto de dominio a eliminar.
     */
    protected abstract void securityDelete(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación de modificar.
     * 
     * @param dto
     *            objeto de dominio a modificar.
     */
    protected abstract void securityModify(E dto) throws RuleException, BusinessException;

    /**
     * @param dto
     * @param oldDto
     *            Versión anterior de dto.
     */
    protected void securityModify(E dto, E oldDto) throws RuleException, BusinessException {
        securityModify(dto);
    }

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar todos.
     * 
     * @param dto
     *            objeto de dominio sobre el que trabajaremos.
     */
    protected abstract void securityFindAll(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar.
     * 
     * @param dto
     *            objeto de dominio sobre el que trabajaremos.
     */
    protected abstract void securityFind(E dto) throws RuleException, BusinessException;

    /**
     * comprueba si el usuario tiene permisos para relizar la operación buscar por id.
     * 
     * @param dto
     *            objeto de dominio.
     */
    protected abstract void securityFindId(E dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer antes de persistir.
     * 
     * @param dto
     *            objeto a persistir
     */
    protected abstract void beforeCreate(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de persistir.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de eliminar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void beforeDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de eliminar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterDelete(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de modificar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void beforeModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * @param dto
     * @param oldDto
     *            Versión anterior de dto.
     */
    protected void beforeModify(E dto, E oldDto) throws RuleException, BusinessException, ApiException {
        beforeModify(dto);
    }

    /**
     * implementa las operaciones a realizar hacer despues de modificar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterModify(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * @param dto
     * @param oldDto
     *            Versión anterior de dto.
     */
    protected void afterModify(E dto, E oldDto) throws RuleException, BusinessException, ApiException {
        afterModify(dto);
    }

    /**
     * implementa las operaciones a realizar hacer antes de buscar por id.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void beforeFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar por id.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterFindById(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer antes de buscar todos.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void beforeFindAll(E dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar todos.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterFindAll(List<E> dto) throws RuleException, BusinessException;

    /**
     * implementa las operaciones a realizar hacer antes de buscar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract E beforeFind(E dto) throws RuleException, BusinessException, ApiException;

    /**
     * implementa las operaciones a realizar hacer despues de buscar.
     * 
     * @param dto
     *            objeto de dominio
     */
    protected abstract void afterFind(List<E> list, E dto) throws RuleException, BusinessException;

    public DAO getDao() {
        return dao;
    }

    public void setDao(DAO dao) {
        this.dao = dao;
    }

    protected void errOracle(BusinessInternalException e) throws RuleException {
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
