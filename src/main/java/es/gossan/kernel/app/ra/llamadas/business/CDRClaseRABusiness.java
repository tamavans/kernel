package es.gossan.kernel.app.ra.llamadas.business;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseCargarRADTO;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.CDRClaseRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CDRClaseRABusiness extends AdapterBasicBusiness<CDRClaseRADTO, CDRClaseRAMapper> implements ICDRClaseRABusiness {

    private static final long serialVersionUID = -8162809593587282726L;
    private static final Logger logger = LoggerFactory.getLogger(CDRClaseRABusiness.class);
    private static final String MASK = "YYYYMMDDHHmmssms_";

    private IParamGSBusiness paramGSBusiness;
    private transient DataSource dataSource;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public List<String> cargar(CDRClaseCargarRADTO dto) throws BusinessException {
        try (Connection conn = dataSource.getConnection()) {
            List<String> resultado = new ArrayList<>();
            String jarFile;
            Class clase;
            ParamGSDTO param;
            String directorio;
            ClassLoader classLoader = null;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DIRECTORIO_CARGA_CDR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorio = param.getValor();
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Falta parámetro DIRECTORIO_CARGA_CDR");
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.JAR_FILE_CARGA_CDR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                jarFile = param.getValor();
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Falta parámetro JAR_FILE_CARGA_CDR");
            }

            File f = new File(jarFile);
            if (!f.exists() || !f.canRead()) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Imposible leer el JAR");
            }

            Path ficheroDestino = Paths.get(directorio + (new SimpleDateFormat(MASK)).format(new Date()) + dto.getFile().getName());

            // Guardamos el contenido el CDR en disco
            FileUtils.writeByteArrayToFile(ficheroDestino.toFile(), dto.getFile().getStream());

            URL[] urls = { new URL("jar:file:" + jarFile + "!/") };
            classLoader = URLClassLoader.newInstance(urls, Thread.currentThread().getContextClassLoader());
            clase = classLoader.loadClass(dto.getCdrClase().getClase());

            if (dto.getCodPeriodo() == null) {
                resultado.add((String) clase.getMethod("loadData", Connection.class, Path.class).invoke(clase.newInstance(), conn, ficheroDestino));
            } else {
                resultado.add((String) clase.getMethod("loadData", Connection.class, Path.class, Long.class, Boolean.class)
                        .invoke(clase.newInstance(), conn, ficheroDestino, dto.getCodPeriodo(), dto.getBorrarDatosPeriodo()));
            }

            return resultado;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

}