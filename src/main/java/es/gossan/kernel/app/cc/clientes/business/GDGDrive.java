package es.gossan.kernel.app.cc.clientes.business;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;

import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class GDGDrive implements IGestionDocumentalStrategy {

    private static final Logger logger = LoggerFactory.getLogger(GDGDrive.class);

    /** Application name. */
    private static final String APPLICATION_NAME = "Drive4Gosbilling";

    /** Directory to store user credentials for this application. */
    private static final java.io.File DATA_STORE_DIR = new java.io.File(System.getProperty("user.home"), ".credentials/drive-gossan");

    /** Global instance of the {@link FileDataStoreFactory}. */
    private static FileDataStoreFactory fileDataStoreFactory;

    /** Global instance of the JSON factory. */
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    /** Global instance of the HTTP transport. */
    private static HttpTransport httpTransport;

    /**
     * Global instance of the scopes required by this quickstart.
     *
     * If modifying these scopes, delete your previously saved credentials at ~/.credentials/drive-java-quickstart
     */
    private static final java.util.List<String> SCOPES = Arrays.asList(DriveScopes.DRIVE_METADATA, DriveScopes.DRIVE_FILE, DriveScopes.DRIVE);

    private Drive service = null;
    private String pathKey = null;
    private String directory = null;

    static {
        try {
            httpTransport = GoogleNetHttpTransport.newTrustedTransport();
            fileDataStoreFactory = new FileDataStoreFactory(DATA_STORE_DIR);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public GDGDrive(String pathKey, String dir) {
        this.pathKey = pathKey;
        this.directory = dir;
    }

    /**
     * Build and return an authorized Drive client service.
     * 
     * @return an authorized Drive client service
     * @throws IOException
     * @throws BusinessException
     */
    private Drive getService() throws IOException, BusinessException {
        if (service == null) {
            if (!StringUtils.isBlank(pathKey)) {
                GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(GsonFactory.getDefaultInstance(),
                        new InputStreamReader(new FileInputStream(new java.io.File(pathKey))));

                // Build flow and trigger user authorization request.
                GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, GsonFactory.getDefaultInstance(),
                        clientSecrets, SCOPES).setDataStoreFactory(fileDataStoreFactory).setAccessType("offline").build();
                Credential credential = new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");

                service = new Drive.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(APPLICATION_NAME).build();
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "pathKey is blank");
            }
        }

        return service;
    }

    @Override
    public byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException {

        ByteArrayOutputStream baos = null;
        try {

            FileList result = getService().files().list().setQ("name='" + dto.getId() + "' and '" + directory + "' in parents").setFields("files(id)")
                    .execute();
            List<File> files = result.getFiles();
            if (files != null && files.size() == 1) {
                baos = new ByteArrayOutputStream();
                getService().files().get(files.get(0).getId()).executeMediaAndDownloadTo(baos);
            } else {
                if (files == null) {
                    logger.error("No encontrado");
                } else {
                    logger.error("Hay más de un resultado, el documento debe ser único.");
                }
            }
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        return baos != null ? baos.toByteArray() : null;
    }

    public String createDirectory(String name) throws BusinessException {
        try {
            File fileMetadata = new File();
            fileMetadata.setName(name);
            fileMetadata.setMimeType("application/vnd.google-apps.folder");
            fileMetadata.setDescription("Gestión Documental " + APPLICATION_NAME + " # PERFIL: " + name);

            File file = getService().files().create(fileMetadata).setFields("id, description").execute();
            directory = file.getId();
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return directory;
    }

    @Override
    public void persistFile(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            File fileMetadata = new File();
            fileMetadata.setName(String.valueOf(dto.getId()));
            StringBuilder sbuild = new StringBuilder();
            sbuild.append("Nombre: ").append(dto.getName()).append(" ; C").append(String.valueOf(dto.getCodCliente())).append("#");
            if (!StringUtils.isBlank(dto.getTipo())) {
                sbuild.append(" ; T").append(dto.getTipo()).append("#");
            }
            fileMetadata.setDescription(sbuild.toString());
            fileMetadata.setParents(Arrays.asList(directory));
            InputStreamContent isc = new InputStreamContent("application/octet-streams", new ByteArrayInputStream(dto.getBinFichero()));
            getService().files().create(fileMetadata, isc).setFields("id,description,parents").execute();
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            FileList result = getService().files().list().setQ("name='" + dto.getId() + "' and '" + directory + "' in parents").setFields("files(id)")
                    .execute();
            List<File> files = result.getFiles();
            if (files != null && files.size() == 1) {
                getService().files().delete(files.get(0).getId()).execute();
            }
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public boolean exists(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            FileList result = getService().files().list().setQ("name='" + dto.getId() + "' and '" + directory + "' in parents").setFields("files(id)")
                    .execute();
            List<File> files = result.getFiles();
            return (files != null && files.size() > 1);
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

}
