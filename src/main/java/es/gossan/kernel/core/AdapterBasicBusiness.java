package es.gossan.kernel.core;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

public abstract class AdapterBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends BasicBusiness<E, DAO> {

    @Autowired(required = true)
    protected transient IUtilsMessages utilsMessages;

    private static final long serialVersionUID = -2927415315100850308L;
    private static final String ID = "id";

    protected AdapterBasicBusiness() {
    }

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
    protected void securityFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFind(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindId(E dto) throws RuleException, BusinessException {
    }

    // Operaciones CRUD

    @Override
    protected void beforeCreate(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
        }
    }

    @Override
    protected void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeDelete(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
        }
        if (dto.getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);
        }
    }

    @Override
    protected void afterDelete(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeModify(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
        }
        if (dto.getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);
        }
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
    protected void beforeFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindAll(List<E> list) throws RuleException, BusinessException {
    }

    @Override
    protected E beforeFind(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
        return dto;
    }

    @Override
    protected void afterFind(List<E> list, E dto) throws RuleException, BusinessException {
    }

}
