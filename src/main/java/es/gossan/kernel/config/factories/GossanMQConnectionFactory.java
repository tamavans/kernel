package es.gossan.kernel.config.factories;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.mq.connector.GossanMQConnector;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Configuration
public class GossanMQConnectionFactory {

    private static final Logger logger = LoggerFactory.getLogger(GossanMQConnectionFactory.class);

    private static final Map<ConnectionProfileEnum, GossanMQConnector> cache;

    @Autowired
    private IContextApp contextApp;

    @Autowired
    private RestTemplate restTemplate;

    static {
        cache = new TreeMap<>();
    }

    @Bean
    @Scope("prototype")
    public GossanMQConnector gossanMQConnector() {
        GossanMQConnector conn = null;
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            conn = cache.get(user.getConnectionProfile());
            if (conn == null) {
                conn = createConnector();
                if (conn != null)
                    cache.put(user.getConnectionProfile(), conn);
            }
        }
        return conn;
    }

    private GossanMQConnector createConnector() {
        GossanMQConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_USERNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                conn = new GossanMQConnector(url, username, passwd, restTemplate);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
}
