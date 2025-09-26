package es.gossan.kernel.app.it.tvup;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.tvup.LoginTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.ParamTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.ParamValuesTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.PlanTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusAbstractDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusReadDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

/**
 * Debe ser session o request
 */

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TVPlusBusiness implements ITVPlusBusiness {

    private static final Logger logger = LoggerFactory.getLogger(TVPlusBusiness.class);
    private static final Map<String, String> manageToken = new ConcurrentHashMap<>(1);

    protected FinalParamGSEnum tvPlusUsr = FinalParamGSEnum.TVPLUS_USR;
    protected FinalParamGSEnum tvPlusPwd = FinalParamGSEnum.TVPLUS_PWD;

    private IContextApp contextApp;
    private IParamGSBusiness paramGSBusiness;

    private String urlBase;

    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                urlBase = p.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private ClassicHttpResponse doRequest(Method method, String url, String data) throws GosConnectionException {
        ClassicHttpResponse response = null;
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put("x-access-token", getToken(false));

        response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        if (response != null && (response.getCode() == HttpStatus.SC_UNAUTHORIZED || response.getCode() == HttpStatus.SC_FORBIDDEN)) {
            header.put(HttpHeaders.AUTHORIZATION, getToken(true));
            response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        }

        return response;
    }

    private String getToken(boolean forceNew) {
        String token = null;
        GosUserDTO gsuser = contextApp.getUser();
        if (gsuser != null) {
            token = manageToken.get(gsuser.getConnectionProfile().name());
            if (StringUtils.isBlank(token) || forceNew) {
                try {
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        String urlService = param.getValor();
                        String username = null;
                        String passwd = null;
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_USR);
                        if (param != null) {
                            username = param.getValor();
                        }
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_PWD);
                        if (param != null) {
                            passwd = param.getValor();
                        }
                        if (passwd == null) {
                            passwd = "";
                        }
                        if (username == null) {
                            username = "";
                        }

                        Map<String, String> header = new HashMap<>();
                        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

                        ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, header, urlService + "auth/login",
                                "{ \"username\": \"" + username + "\", \"password\": \"" + passwd + "\"}", ContentType.APPLICATION_JSON);
                        if (response != null && response.getCode() == HttpStatus.SC_OK) {
                            ObjectMapper omap = new ObjectMapper();
                            omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                            LoginTVPlusDTO ldto = omap.readValue(response.getEntity().getContent(), new TypeReference<LoginTVPlusDTO>() {
                            });
                            if (ldto != null && !StringUtils.isBlank(ldto.getToken())) {
                                manageToken.put(gsuser.getConnectionProfile().name(), ldto.getToken());
                                token = ldto.getToken();
                            }
                        }

                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

        }
        return token;
    }

    public UserTVPlusDTO createUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            addDomainCarrier(dto);

            ClassicHttpResponse response = doRequest(Method.POST, urlBase + "user/register", omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusDTO>() {
                    });
                } else {
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public void addDomainCarrier(UserTVPlusDTO dto) {
        // se añade el dominio del usuario como carrier.
        GosUserDTO guser = contextApp.getUser();
        if (guser != null) {
            List<DomainDTO> li = guser.getDominios();
            if (li != null && !li.isEmpty()) { // nos quedamos con el por defecto, si no tiene con el primero.
                dto.setCarrier(String.valueOf(li.get(0).getId()));
                for (DomainDTO d : li) {
                    if (d.getDf() != null && d.getDf() == 1) {
                        dto.setCarrier(d.getName());
                        break;
                    }
                }
            }
        }
    }

    public UserTVPlusReadDTO updateUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(Include.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            dto.setId(null); // No está permitido en el update
            dto.setDni(null); // No está permitido en el update

            ClassicHttpResponse response = doRequest(Method.PUT, urlBase + "user/" + dto.getUsername(), omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map != null && map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public UserTVPlusReadDTO getUser(UserTVPlusAbstractDTO dto) throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            ClassicHttpResponse response = doRequest(Method.GET, urlBase + "user/id/" + dto.getId(), "");
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    if (response.getCode() == HttpStatus.SC_NOT_FOUND) {
                        return null;
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public List<PlanTVPlusDTO> getPlans() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            ClassicHttpResponse response = doRequest(Method.GET, urlBase + "carrier/plans", "");
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<List<PlanTVPlusDTO>>() {
                    });
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public List<ParamValuesTVPlusDTO> statusUser() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            ClassicHttpResponse response = doRequest(Method.GET, urlBase + "config/param/statusUser", "");
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    ParamTVPlusDTO p = omap.readValue(response.getEntity().getContent(), new TypeReference<ParamTVPlusDTO>() {
                    });
                    if (p != null)
                        return p.getValues();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public UserTVPlusReadDTO deleteUser(UserTVPlusAbstractDTO dto) throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            ClassicHttpResponse response = doRequest(Method.DELETE, urlBase + "user/delete?username=" + dto.getUsername(), "");
            if (response != null) {
                if (response.getCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    if (response.getCode() == HttpStatus.SC_NOT_FOUND || response.getCode() == HttpStatus.SC_FORBIDDEN) {
                        return null;
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error: " + response.getCode());
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return null;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}
