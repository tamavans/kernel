package es.gossan.kernel.security;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Service;

import es.gossan.common.utils.Constantes;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

@Service
public class ObfuscatedFileService implements IObfuscatedFileService {

    private static final String ARCHIVO_SEGURO_NO_ENCONTRADO_S_CON_PATH_S = "Archivo seguro no encontrado [%s] con path [%s]";

    private final IContextApp contextApp;

    public ObfuscatedFileService(IContextApp contextApp) {
        super();

        this.contextApp = contextApp;
    }

    @Override
    public boolean exists(String id) throws BusinessException {
        id = idForProfile(id);
        Path path = obfuscatePath(id);
        return Files.exists(path);
    }

    @Override
    public void save(String id, InputStream input) throws BusinessException {
        try {
            id = idForProfile(id);
            Path path = obfuscatePath(id);

            // Crear directorios padre si no existen
            Files.createDirectories(path.getParent());

            Files.copy(input, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public InputStream recover(String id) throws BusinessException {
        try {
            id = idForProfile(id);
            Path path = obfuscatePath(id);

            if (!Files.exists(path))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(ARCHIVO_SEGURO_NO_ENCONTRADO_S_CON_PATH_S, id, path));

            byte[] content = Files.readAllBytes(path);
            return new ByteArrayInputStream(content);

        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void delete(String id) throws BusinessException {
        try {
            id = idForProfile(id);
            Path path = obfuscatePath(id);

            if (!Files.exists(path))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(ARCHIVO_SEGURO_NO_ENCONTRADO_S_CON_PATH_S, id, path));

            // Borrar el archivo
            Files.delete(path);

            // Borrar directorios vacíos hacia arriba hasta PATH_SECURE_FILE
            Path parent = path.getParent();
            Path root = Paths.get(Constantes.App.PATH_SECURE_FILE);

            while (parent != null && !parent.equals(root)) {
                if (isDirectoryEmpty(parent)) {
                    Files.delete(parent);
                    parent = parent.getParent();
                } else {
                    break; // Si no está vacío, detener
                }
            }

        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Path getPath(String id) throws BusinessException {
        id = idForProfile(id);
        Path path = obfuscatePath(id);

        if (!Files.exists(path))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(ARCHIVO_SEGURO_NO_ENCONTRADO_S_CON_PATH_S, id, path));

        return path;
    }

    /**
     * Genera la ruta completa ofuscada para un ID dado usando SHA-256. Se crea dos subdirectorio con los cuatro primeros caracteres del hash para
     * distribuir archivos.
     * 
     * @param id
     *            identificador único del archivo
     * @return ruta completa del archivo asociado al identificado
     */
    private Path obfuscatePath(String id) throws BusinessException {
        try {
            if (id == null || id.isBlank())
                throw new IllegalArgumentException("id no puede ser nulo o vacío");

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(id.getBytes(StandardCharsets.UTF_8));

            // Convertir hash a hexadecimal
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            String hash = hex.toString();

            // Crear 2 niveles de subdirectorios usando los primeros 4 caracteres
            String subdir1 = hash.substring(0, 2);
            String subdir2 = hash.substring(2, 4);

            return Paths.get(Constantes.App.PATH_SECURE_FILE, subdir1, subdir2, hash);

        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /** Comprueba si un directorio está vacío */
    private boolean isDirectoryEmpty(Path dir) throws IOException {
        try (var entries = Files.newDirectoryStream(dir)) {
            return !entries.iterator().hasNext();
        }
    }

    private String idForProfile(String id) {
        return contextApp.getProfile().name() + id;
    }
}
