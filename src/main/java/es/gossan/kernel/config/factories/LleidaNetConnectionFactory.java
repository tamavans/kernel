package es.gossan.kernel.config.factories;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.it.lleidaNet.connector.LleidaNetConnector;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Configuration
public class LleidaNetConnectionFactory {

    private static final Logger logger = LoggerFactory.getLogger(LleidaNetConnectionFactory.class);

    private static final Map<ConnectionProfileEnum, LleidaNetConnector> cache;

    @Autowired
    private IContextApp contextApp;

    static {
        cache = new TreeMap<ConnectionProfileEnum, LleidaNetConnector>();
    }

    public LleidaNetConnector lleidaNetConnector() {
        LleidaNetConnector conn = null;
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

    private LleidaNetConnector createConnector() {
        LleidaNetConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String user = null;
                String password = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_PASSWORD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    password = param.getValor();
                }

                param = null;
                conn = new LleidaNetConnector(url, user, password);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}
