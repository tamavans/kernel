package es.gossan.kernel.app.it.intranet.business;

import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IUserIntranetBusiness {

    boolean isActive();

    void create(UserIntranetDTO userIntranet) throws BusinessException, RuleException;

    void delete(UserIntranetDTO userIntranet) throws BusinessException, RuleException;

    void modify(UserIntranetDTO oldUserIntranet, UserIntranetDTO newUserIntranet) throws BusinessException, RuleException;

    UserIntranetDTO find(UserIntranetDTO userIntranet) throws BusinessException;

    void checkForNew(UserIntranetDTO userIntranet) throws RuleException, BusinessException;

    void checkForUpdate(UserIntranetDTO oldUserIntranet, UserIntranetDTO newUserIntranet) throws RuleException, BusinessException;
}
