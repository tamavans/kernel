package es.gossan.kernel.config.factories;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.ContextLoader;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.core.utils.CacheUtil;
import es.gossan.kernel.app.it.vidsigner.connector.VIDsignerConnector;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class VIDsignerConnectionFactory {

    private static final String FALTA_PARAMETRO = "Falta parámetro ";

    private static final int MAX_TIME_ALIVE = 1000 * 60 * 30; // 30 minutos

    private static final Logger logger = LoggerFactory.getLogger(VIDsignerConnectionFactory.class);

    private IContextApp contextApp;

    public VIDsignerConnector vIDsignerConnector() {

        GosUserDTO user = contextApp.getUser();
        String profile = user.getConnectionProfile().name();

        VIDsignerConnector connector = (VIDsignerConnector) CacheUtil.service.getResource( //
                profile, //
                this.getClass().getName(), //
                VIDsignerConnector.class.getName() //
        );

        if (connector == null) {
            connector = createConnector();

            if (connector != null)
                CacheUtil.service.addResource( //
                        profile, //
                        this.getClass().getName(), //
                        VIDsignerConnector.class.getName(), //
                        connector, //
                        MAX_TIME_ALIVE //
                );
        }

        return connector;
    }

    private VIDsignerConnector createConnector() {
        VIDsignerConnector connector = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            String param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_URL);
            if (!StringUtils.isBlank(param)) {
                String url = param;
                String clientId = null;
                String clientSecret = null;
                String username = null;
                String password = null;

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                if (param != null && !StringUtils.isBlank(param)) {
                    clientId = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                if (param != null && !StringUtils.isBlank(param)) {
                    clientSecret = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_USERNAME);
                if (param != null && !StringUtils.isBlank(param)) {
                    username = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_USERNAME);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_PASSWORD);
                if (param != null && !StringUtils.isBlank(param)) {
                    password = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_PASSWORD);
                }

                connector = new VIDsignerConnector(url, username, password, clientId, clientSecret);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return connector;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    @Autowired
    public void setCachePool(CachePool cachePool) {
        this.cachePool = cachePool;
    }
}
