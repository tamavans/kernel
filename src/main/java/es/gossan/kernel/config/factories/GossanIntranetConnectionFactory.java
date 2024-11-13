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
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.it.intranet.connector.GossanIntranetConnector;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Configuration
public class GossanIntranetConnectionFactory {

    private static final Logger logger = LoggerFactory.getLogger(GossanIntranetConnectionFactory.class);

    private static final Map<ConnectionProfileEnum, GossanIntranetConnector> cache;

    @Autowired
    private IContextApp contextApp;

    static {
        cache = new TreeMap<>();
    }

    @Bean
    @Scope("prototype")
    public GossanIntranetConnector gossanIntranetConnector() {
        GossanIntranetConnector conn = null;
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

    private GossanIntranetConnector createConnector() {
        GossanIntranetConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String token = null;
                String datasource = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    token = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_DATASOURCE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    datasource = param.getValor();
                }

                conn = new GossanIntranetConnector(url, token, datasource);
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
