package es.gossan.kernel.config.factories;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.core.utils.CacheUtil;
import es.gossan.it.lleidanet.LleidaNetConnector;
import es.gossan.it.lleidanet.LleidaNetService;
import es.gossan.it.lleidanet.LleidaNetServiceImpl;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class LleidaNetServiceFactory {

    private static final Logger logger = LoggerFactory.getLogger(LleidaNetServiceFactory.class);

    private final IContextApp contextApp;

    @Autowired
    public LleidaNetServiceFactory(IContextApp contextApp) {
        super();

        this.contextApp = contextApp;
    }

    public LleidaNetService lleidaNetService() {
        LleidaNetService lleidaNetService = null;
        GosUserDTO user = contextApp.getUser();

        if (user != null) {
            LleidaNetConnector lleidaNetConnector = CacheUtil.service.getResource(//
                    user.getConnectionProfile().name(), //
                    this.getClass().getName(), //
                    LleidaNetConnector.class.getName(), //
                    LleidaNetConnector.class);

            if (lleidaNetConnector == null) {
                lleidaNetConnector = createConnector();

                if (lleidaNetConnector != null)
                    CacheUtil.service.addResource( //
                            user.getConnectionProfile().name(), //
                            this.getClass().getName(), //
                            LleidaNetConnector.class.getName(), //
                            lleidaNetConnector, CacheUtil.MAX_TIME_ALIVE_NO_EXPIRATION);
            }

            if (lleidaNetConnector != null)
                lleidaNetService = new LleidaNetServiceImpl(lleidaNetConnector);
        }

        return lleidaNetService;
    }

    private LleidaNetConnector createConnector() {
        try {
            IParamGSBusiness paramBusiness = contextApp.getBean(IParamGSBusiness.class);

            String url = paramBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_URL);

            if (StringUtils.isBlank(url))
                return null;

            String user = paramBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_USER);

            if (StringUtils.isBlank(user))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, FinalParamGSEnum.LLEIDA_NET_USER));

            String password = paramBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_PASSWORD);

            String apiKeyClickAndSignOpenum = paramBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_API_KEY_CLICK_AND_SING_OPENUM);
            if (StringUtils.isNotBlank(apiKeyClickAndSignOpenum))
                password = null;

            if (StringUtils.isBlank(password) && StringUtils.isBlank(apiKeyClickAndSignOpenum))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X,
                        FinalParamGSEnum.LLEIDA_NET_API_KEY_CLICK_AND_SING_OPENUM));

            return new LleidaNetConnector(url, user, password, apiKeyClickAndSignOpenum);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return null;
    }

}
