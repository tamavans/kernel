package es.gossan.kernel.app.it.intranet.business;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.it.intranet.connector.GossanIntranetConnector;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class UserIntranetBusiness implements IUserIntranetBusiness {

    @Autowired
    private RestTemplate restTemplate;
    private GossanIntranetConnector gossanIntranetConnector;
    private IUtilsMessages utilsMessages;

    public void init() {
        // No hacemos nada
    }

    @Override
    public boolean isActive() {
        return gossanIntranetConnector != null && !StringUtils.isBlank(gossanIntranetConnector.urlService());
    }

    @Override
    public void create(UserIntranetDTO userIntranet) throws BusinessException, RuleException {
        if (isActive() && !StringUtils.isBlank(userIntranet.getUsername())) {
            try {
                userIntranet = new UserIntranetDTO(userIntranet.getUsername());
                userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user");

                restTemplate.exchange(urlServicice.toString(), HttpMethod.POST,
                        new HttpEntity<UserIntranetDTO>(userIntranet, gossanIntranetConnector.header()), Void.class);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    public void modify(UserIntranetDTO oldUserIntranet, UserIntranetDTO newUserIntranet) throws BusinessException, RuleException {
        if (isActive() && !StringUtils.equals(oldUserIntranet.getUsername(), newUserIntranet.getUsername())) {

            if (StringUtils.isNotBlank(oldUserIntranet.getUsername()) && StringUtils.isNotBlank(newUserIntranet.getUsername())) {
                // si existe --> mejor buscar en el sistema.
                doUpdate(oldUserIntranet, newUserIntranet);
            } else {
                if (StringUtils.isNotBlank(oldUserIntranet.getUsername()) && StringUtils.isBlank(newUserIntranet.getUsername())) {
                    delete(newUserIntranet);
                } else {
                    if (StringUtils.isNotBlank(newUserIntranet.getUsername())) {
                        create(newUserIntranet);
                    }
                }
            }
        }
    }

    private void doUpdate(UserIntranetDTO oldUserIntranet, UserIntranetDTO newUserIntranet) throws BusinessException {
        try {
            UserIntranetDTO userIntranet = null;

            userIntranet = new UserIntranetDTO(newUserIntranet.getUsername());
            userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                    .append(URLEncoder.encode(oldUserIntranet.getUsername(), StandardCharsets.UTF_8.name()));

            restTemplate.exchange(urlServicice.toString(), HttpMethod.PUT,
                    new HttpEntity<UserIntranetDTO>(userIntranet, gossanIntranetConnector.header()), Void.class);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void delete(UserIntranetDTO userIntranet) throws BusinessException, RuleException {
        if (isActive() && StringUtils.isNotBlank(userIntranet.getUsername())) {
            try {
                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                        .append(URLEncoder.encode(userIntranet.getUsername(), StandardCharsets.UTF_8.name()));

                restTemplate.exchange(urlServicice.toString(), HttpMethod.DELETE, new HttpEntity<Object>(gossanIntranetConnector.header()),
                        Void.class);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    public UserIntranetDTO find(UserIntranetDTO userIntranet) throws BusinessException {
        try {
            if (isActive() && StringUtils.isNotBlank(userIntranet.getUsername())) {
                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/")
                        .append(URLEncoder.encode(userIntranet.getUsername(), StandardCharsets.UTF_8.name()));

                ResponseEntity<UserIntranetDTO> responseEntity = restTemplate.exchange(urlServicice.toString(), HttpMethod.GET,
                        new HttpEntity<Object>(gossanIntranetConnector.header()), UserIntranetDTO.class);

                if (responseEntity.getBody() != null) {
                    return responseEntity.getBody();
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void checkForNew(UserIntranetDTO userIntranet) throws RuleException, BusinessException {
        if (isActive() && StringUtils.isNoneBlank(userIntranet.getUsername())) {
            exists(userIntranet);
        }
    }

    @Override
    public void checkForUpdate(UserIntranetDTO oldUserIntranet, UserIntranetDTO newUserIntranet) throws RuleException, BusinessException {
        if (isActive() && !StringUtils.equals(oldUserIntranet.getUsername(), newUserIntranet.getUsername())
                && !StringUtils.isBlank(newUserIntranet.getUsername())) {
            exists(newUserIntranet);
        }
    }

    private void exists(UserIntranetDTO userIntranet) throws BusinessException, RuleException {
        UserIntranetDTO userCustomerArea = find(userIntranet);
        if (userCustomerArea != null && StringUtils.isNotBlank(userCustomerArea.getUsername()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void setGossanIntranetConnector(GossanIntranetConnector gossanIntranetConnector) {
        this.gossanIntranetConnector = gossanIntranetConnector;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
