package es.gossan.kernel.it.external;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class ExternalFunctionsBusiness implements IExternalFunctionsBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ExternalFunctionsBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private DataSourceTransactionManager dsManager;

    private String pathJarFile;

    @Override
    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXTERNAL_FUNCTIONS_PATH_JAR_FILE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                pathJarFile = param.getValor();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public boolean isActive() {
        return StringUtils.isNotBlank(pathJarFile);
    }

    @Override
    public StreamDTO generarRecibo(long numFactInterno, String numFactura) throws BusinessException {
        if (isActive()) {
            String classRecibo = null;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXTERNAL_FUNCTIONS_CLASS_RECIBO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                classRecibo = param.getValor();
            }

            if (StringUtils.isNotBlank(classRecibo)) {
                try (Connection connection = dsManager.getDataSource().getConnection()) {

                    Class<?> newClass = loadClass(classRecibo);

                    return new StreamDTO((byte[]) newClass.getMethod("generarReciboPDF", Connection.class, long.class).invoke(newClass.newInstance(),
                            connection, numFactInterno), TipoReportingEnum.PDF.getContentType(), numFactura);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Funcionalidad generar recibo no activa");
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Funcionalidad external functions no activa");
        }
    }

    private Class<?> loadClass(String className) throws ClassNotFoundException, IOException {
        URL[] urls = { new URL("jar:file:" + pathJarFile + "!/") };

        try (URLClassLoader urlClassLoader = URLClassLoader.newInstance(urls, Thread.currentThread().getContextClassLoader())) {
            return urlClassLoader.loadClass(className);
        }
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
