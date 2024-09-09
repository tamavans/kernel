package es.gossan.kernel.app.cc.clientes;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.io.IOUtils;

import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalStrategy;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.utils.UtilsEnum;

public class GDDisk implements IGestionDocumentalStrategy {

    private String path = null;

    public GDDisk(String path) {
        this.path = path;
    }

    @Override
    public byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException {
        File f = new File(path + File.separator + String.valueOf(dto.getId()));

        try (FileInputStream fis = new FileInputStream(f)) {
            return IOUtils.toByteArray(fis);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
    }

    @Override
    public void persistFile(GestionDocumentalCCDTO dto) throws BusinessException {
        File file = new File(path + File.separator + String.valueOf(dto.getId()));
        if (file.exists()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format("El fichero %s ya existe", path + File.separator + String.valueOf(dto.getId())));
        }

        try (FileOutputStream fos = new FileOutputStream(file);) {
            fos.write(dto.getBinFichero());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            Path p = Paths.get(path + File.separator + String.valueOf(dto.getId()));
            if (Files.exists(p)) {
                if (Files.isDirectory(p)) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            String.format("%s es un directorio", path + File.separator + String.valueOf(dto.getId())));
                }
                Files.delete(p);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public boolean exists(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            return Files.exists(Paths.get(path + File.separator + String.valueOf(dto.getId())));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

}
