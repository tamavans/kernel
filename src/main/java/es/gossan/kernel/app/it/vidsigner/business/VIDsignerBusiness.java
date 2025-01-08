package es.gossan.kernel.app.it.vidsigner.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.squareup.okhttp.logging.HttpLoggingInterceptor;
import com.squareup.okhttp.logging.HttpLoggingInterceptor.Level;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.vidsigner.client.api.DevicesApi;
import es.gossan.it.vidsigner.client.api.DocumentsApi;
import es.gossan.it.vidsigner.client.api.SignedDocumentsApi;
import es.gossan.it.vidsigner.client.model.DeviceDTO;
import es.gossan.it.vidsigner.client.model.DocumentDTO;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;
import es.gossan.it.vidsigner.client.model.DocumentStatusEnum;
import es.gossan.it.vidsigner.client.model.LanguageEnum;
import es.gossan.it.vidsigner.client.model.SignatureNotificationEmailDTO;
import es.gossan.it.vidsigner.client.model.SignatureTypeEnum;
import es.gossan.it.vidsigner.client.model.SignerDTO;
import es.gossan.it.vidsigner.client.model.TypeOfIdEnum;
import es.gossan.it.vidsigner.client.model.VisibleDTO;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.it.vidsigner.connector.VIDsignerConnector;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import jakarta.annotation.PostConstruct;

@Component("vIDsignerBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VIDsignerBusiness implements IVIDsignerBusiness {

    private static final long serialVersionUID = 8078133493355852772L;

    private static final Logger LOGGER = LoggerFactory.getLogger(VIDsignerBusiness.class);

    private static final String ERROR_NO_ACTIVO = "VIDsigner no está disponible, revise si se ha producido un error o falta algún parámetro por configurar";
    private static final String FALTA_PARAMETRO = "Falta parámetro %s";
    private static final String USER_AGENT = "gossan-gosbilling";
    private static final String PRE_EXTERNAL_ID = "VIDsigner_";

    @Autowired(required = false)
    private VIDsignerConnector vIDsignerConnector;
    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private INumSerieBIBusiness numSerieBIBusiness;
    @Autowired
    private IEmpresaBIBusiness empresaBIBusiness;

    private DevicesApi devicesApi;
    private DocumentsApi documentsApi;
    private SignedDocumentsApi signedDocumentsApi;

    private boolean activo = true;

    private boolean paramDownloadReport;
    private boolean paramDeleteDocument;
    private LanguageEnum paramDefaultLanguage;
    private TreeMap<Integer, Integer> paramSignaturePage = new TreeMap<>();
    private TreeMap<Integer, Integer> paramSignaturePositionX = new TreeMap<>();
    private TreeMap<Integer, Integer> paramSignaturePositionY = new TreeMap<>();
    private TreeMap<Integer, Integer> paramSignatureSizeX = new TreeMap<>();
    private TreeMap<Integer, Integer> paramSignatureSizeY = new TreeMap<>();
    private TreeMap<Integer, String> paramSignatureField = new TreeMap<>();
    private String paramIssuerName;
    private String paramNotificationUrl;
    private TreeMap<LanguageEnum, String> paramNotificationEmailSubject = new TreeMap<>();
    private TreeMap<LanguageEnum, String> paramNotificationEmailBody = new TreeMap<>();

    private List<LanguageEnum> languagesAllowed = Arrays.asList(LanguageEnum.SPANISH, LanguageEnum.CATALAN, LanguageEnum.ENGLISH,
            LanguageEnum.ITALIAN, LanguageEnum.GERMAN, LanguageEnum.FRENCH);

    @PostConstruct
    private void init() {
        try {
            if (vIDsignerConnector == null) {
                activo = false;
            } else {

                HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {

                    @Override
                    public void log(String message) {
                        if (LOGGER.isInfoEnabled())
                            LOGGER.info(message);
                    }
                });
                httpLoggingInterceptor.setLevel(Level.BODY);

                devicesApi = new DevicesApi();
                devicesApi.getApiClient().setUserAgent(USER_AGENT);
                devicesApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
                devicesApi.getApiClient().setDebugging(true);

                documentsApi = new DocumentsApi();
                documentsApi.getApiClient().setUserAgent(USER_AGENT);
                documentsApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
                documentsApi.getApiClient().setDebugging(true);

                signedDocumentsApi = new SignedDocumentsApi();
                signedDocumentsApi.getApiClient().setUserAgent(USER_AGENT);
                signedDocumentsApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
                signedDocumentsApi.getApiClient().setDebugging(true);

                configParam();
            }
        } catch (Exception ex) {
            activo = false;
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    private void configParam() throws BusinessException {
        paramDeleteDocument = StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DELETE_DOCUMENT));
        paramDownloadReport = StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DOWNLOAD_REPORT));
        paramDefaultLanguage = LanguageEnum
                .fromValue(paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_DEFAULT_LANGUAGE, LanguageEnum.SPANISH.getValue()));

        String param;

        for (int index = 1; index <= 100; index++) {
            param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_PAGE + "_" + index);
            if (StringUtils.isNoneBlank(param)) {

                paramSignaturePage.put(index, Integer.valueOf(param));

                param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_POSITION_X + "_" + index);
                if (StringUtils.isBlank(param)) {
                    activo = false;
                    LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_SIGNATURE_POSITION_X + "_" + index));
                } else {
                    paramSignaturePositionX.put(index, Integer.valueOf(param));
                }

                param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_POSITION_Y + "_" + index);
                if (StringUtils.isBlank(param)) {
                    activo = false;
                    LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_SIGNATURE_POSITION_Y + "_" + index));
                } else {
                    paramSignaturePositionY.put(index, Integer.parseInt(param));
                }

                param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_SIZE_X + "_" + index);
                if (StringUtils.isBlank(param)) {
                    activo = false;
                    LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_SIGNATURE_SIZE_X + "_" + index));
                } else {
                    paramSignatureSizeX.put(index, Integer.parseInt(param));
                }

                param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_SIZE_Y + "_" + index);
                if (StringUtils.isBlank(param)) {
                    activo = false;
                    LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_SIGNATURE_SIZE_Y + "_" + index));
                } else {
                    paramSignatureSizeY.put(index, Integer.parseInt(param));
                }

                param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_SIGNATURE_FIELD + "_" + index);
                if (StringUtils.isBlank(param)) {
                    paramSignatureField.put(index, null);
                } else {
                    paramSignatureField.put(index, param);
                }

                for (LanguageEnum language : languagesAllowed) {
                    param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_NOTIFICATION_EMAIL_SUBJECT + "_" + language.getValue());
                    if (StringUtils.isBlank(param)) {
                        if (language == paramDefaultLanguage) {
                            activo = false;
                            LOGGER.warn(String.format(FALTA_PARAMETRO,
                                    FinalParamGSEnum.VID_SIGNER_NOTIFICATION_EMAIL_SUBJECT + "_" + language.getValue()));
                        }
                    } else {
                        paramNotificationEmailSubject.put(language, param);
                    }

                    param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_NOTIFICATION_EMAIL_BODY + "_" + language.getValue());
                    if (StringUtils.isBlank(param)) {
                        if (language == paramDefaultLanguage) {
                            activo = false;
                            LOGGER.warn(
                                    String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_NOTIFICATION_EMAIL_BODY + "_" + language.getValue()));
                        }
                    } else {
                        paramNotificationEmailBody.put(language, param);
                    }
                }
            } else {
                if (index == 1) {
                    activo = false;
                    LOGGER.warn("Es obligatorio indicar la configuración de la página 1");
                } else {
                    break;
                }
            }
        }

        param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_ISSUER_NAME);
        if (StringUtils.isBlank(param)) {
            activo = false;
            LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_ISSUER_NAME));
        } else {
            paramIssuerName = param;
        }

        param = paramGSBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_NOTIFICATION_URL);
        if (StringUtils.isBlank(param)) {
            activo = false;
            LOGGER.warn(String.format(FALTA_PARAMETRO, FinalParamGSEnum.VID_SIGNER_NOTIFICATION_URL));
        } else {
            paramNotificationUrl = param;
        }
    }

    private List<DeviceDTO> devicesGet() throws BusinessException {
        List<DeviceDTO> listDevice = new ArrayList<>();

        try {
            devicesApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
            devicesApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

            listDevice = devicesApi.devicesGet();

            Collections.sort(listDevice, new Comparator<DeviceDTO>() {

                @Override
                public int compare(DeviceDTO o1, DeviceDTO o2) {

                    if (o1.getDeviceName() == null) {
                        return -1;
                    }

                    if (o2.getDeviceName() == null) {
                        return 1;
                    }

                    return o1.getDeviceName().compareTo(o2.getDeviceName());
                }
            });
        } catch (es.gossan.it.rest.client.ApiException ae) {
            if (ae.getCode() != 404) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return listDevice;
    }

    /**
     * Devuelve el identificador único global del documento a firmar.
     */
    private String documentsPost(DocumentDTO document) throws BusinessException {
        try {
            documentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
            documentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

            return documentsApi.documentsPost(document).getDocGUI();
        } catch (es.gossan.it.rest.client.ApiException ae) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void signedDocumentsDelete(String docGUI) throws BusinessException {
        try {
            if (vIDsignerConnector != null) {
                signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
                signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

                signedDocumentsApi.signedDocumentsDelete(docGUI);
            }
        } catch (es.gossan.it.rest.client.ApiException ae) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private DocumentDTO signedDocumentsGet(String docGUI) throws BusinessException {
        try {
            signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
            signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

            return signedDocumentsApi.signedDocumentsGet(docGUI);
        } catch (es.gossan.it.rest.client.ApiException ae) {
            if (ae.getCode() == 404) {
                LOGGER.warn(String.format("DocGUI: %s", docGUI));
                LOGGER.warn(ae.getMessage());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return null;
    }

    private DocumentDTO signedDocumentsReportGet(String docGUI, LanguageEnum lang) throws BusinessException {
        try {
            signedDocumentsApi.getApiClient().setBasePath(vIDsignerConnector.getUrl());
            signedDocumentsApi.getApiClient().setAccessToken(vIDsignerConnector.login().getAccessToken());

            return signedDocumentsApi.signedDocumentsReportGet(docGUI, lang);
        } catch (es.gossan.it.rest.client.ApiException ae) {
            if (ae.getCode() == 404) {
                LOGGER.warn(String.format("DocGUI: %s", docGUI));
                LOGGER.warn(ae.getMessage());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        StringUtils.isNotBlank(ae.getResponseBody()) ? ae.getResponseBody() : ae.getMessage());
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return null;
    }

    @Override
    public List<ItemDTO<String>> getDevicesList() throws BusinessException {
        if (activo) {
            List<ItemDTO<String>> listItem = new ArrayList<>();

            List<DeviceDTO> listDevice = devicesGet();

            for (DeviceDTO deviceLoop : listDevice) {
                listItem.add(new ItemDTO<>(deviceLoop.getDeviceName(), deviceLoop.getDeviceDescription()));
            }

            return listItem;
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    @Override
    public void bioSign(StreamDTO streamContrato, String deviceName, Long codCliente) throws RuleException, BusinessException, ApiException {
        if (activo) {
            sign(streamContrato, codCliente, null, SignatureTypeEnum.BIO, deviceName);
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    @Override
    public void bioSign(StreamDTO streamContrato, String deviceName, Long codCliente, Long codAbonado)
            throws RuleException, BusinessException, ApiException {
        if (activo) {
            sign(streamContrato, codCliente, codAbonado, SignatureTypeEnum.BIO, deviceName);
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    @Override
    public void emailAndAmsSign(StreamDTO streamContrato, Long codCliente) throws RuleException, BusinessException, ApiException {
        if (activo) {
            sign(streamContrato, codCliente, null, SignatureTypeEnum.EMAIL_AND_SMS, null);
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    @Override
    public void emailAndAmsSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) throws RuleException, BusinessException, ApiException {
        if (activo) {
            sign(streamContrato, codCliente, codAbonado, SignatureTypeEnum.EMAIL_AND_SMS, null);
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    private void sign(StreamDTO streamContrato, Long codCliente, Long codAbonado, SignatureTypeEnum signatureType, String deviceName)
            throws RuleException, BusinessException, ApiException {

        ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        DocumentDTO document = new DocumentDTO();

        document.setDocContent(Base64.getEncoder().encodeToString(streamContrato.getStream()));
        document.setFileName(streamContrato.getName());
        document.setOrderedSignatures(false);
        document.setSigners(getSigners(cliente, signatureType, deviceName));
        document.setIssuerName(getIssuerName(cliente));
        document.setNotificationURL(paramNotificationUrl);

        String docGUI = documentsPost(document);

        iniDocument(docGUI, streamContrato.getName(), codCliente, codAbonado);
    }

    private String validatePhoneSignatory(ClienteCCDTO cliente) {
        String phone = null;

        if (UtilsEnum.instance.esTelefonoMovil(cliente.getTxtNumtelf1())) {
            phone = cliente.getTxtNumtelf1();
        }

        if (StringUtils.isBlank(phone) && UtilsEnum.instance.esTelefonoMovil(cliente.getTxtNumtelf2())) {
            phone = cliente.getTxtNumtelf2();
        }

        if (StringUtils.isNotBlank(phone) && !StringUtils.startsWith(phone, "+")) {
            phone = "+34" + phone;
        }

        return phone;
    }

    private String validateEmailSignatory(ClienteCCDTO cliente) {
        String email = null;

        if (StringUtils.isNoneBlank(cliente.getTxtEmail())) {
            String[] split;

            split = UtilsEnum.instance.tokenizer(cliente.getTxtEmail());

            if (split.length > 0) {
                email = split[0]; // Nos quedamos con la primera dirección
            }
        }

        return email;
    }

    // Dependiendo del tipo de firma se permite unos idiomas, para los tipos de firmas permitidos se ha elegido los idiomas más comunes.
    private LanguageEnum getSignerLanguage(ClienteCCDTO cliente) {
        LanguageEnum language = null;

        Locale locale = clienteCCBusiness.findLocale(cliente);

        if (locale != null) {
            language = LanguageEnum.fromValue(locale.getLanguage());
        }

        if (language == null) {
            language = paramDefaultLanguage;
        }

        if (languagesAllowed.contains(language)) {
            return language;
        } else {
            return LanguageEnum.SPANISH;
        }
    }

    private String getIssuerName(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente.getNumSerie() != null && cliente.getNumSerie().getId() != null) {
            EmpresaBIDTO empresa = empresaBIBusiness.findById(numSerieBIBusiness.findById(cliente.getNumSerie()).getEmpresa());

            return empresa.getName();
        } else {
            return paramIssuerName;
        }
    }

    private List<SignerDTO> getSigners(ClienteCCDTO cliente, SignatureTypeEnum signatureType, String deviceName) throws RuleException {

        List<SignerDTO> signers = new ArrayList<>();

        SignerDTO signer = new SignerDTO();

        signer.setDeviceName(deviceName);
        signer.setSignatureType(signatureType);
        signer.setTypeOfID(TypeOfIdEnum.OTHERS);
        signer.setNumberID(cliente.getTxtIndfiscal());
        signer.setSignerName(cliente.getName());
        signer.seteMail(validateEmailSignatory(cliente));
        signer.setPhoneNumber(validatePhoneSignatory(cliente));
        signer.setLanguage(getSignerLanguage(cliente));
        signer.setNotificationEmailMessage(new SignatureNotificationEmailDTO());
        signer.getNotificationEmailMessage()
                .seteMailBody(paramNotificationEmailBody.getOrDefault(signer.getLanguage(), paramNotificationEmailBody.get(paramDefaultLanguage)));
        signer.getNotificationEmailMessage().seteMailSubject(
                paramNotificationEmailSubject.getOrDefault(signer.getLanguage(), paramNotificationEmailSubject.get(paramDefaultLanguage)));

        if (StringUtils.isBlank(signer.getPhoneNumber())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_FIELD_TELEFONO1)));
        }

        if (StringUtils.isBlank(signer.geteMail())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_FIELD_EMAIL)));
        }

        for (Entry<Integer, Integer> entry : paramSignaturePage.entrySet()) {

            VisibleDTO visible = new VisibleDTO();

            visible.setPage(entry.getValue());
            visible.setPosX(paramSignaturePositionX.get(entry.getKey()));
            visible.setPosY(paramSignaturePositionY.get(entry.getKey()));
            visible.setSizeX(paramSignatureSizeX.get(entry.getKey()));
            visible.setSizeY(paramSignatureSizeY.get(entry.getKey()));
            visible.setSignatureField(paramSignatureField.get(entry.getKey()));

            SignerDTO signerCopy = SerializationUtils.clone(signer);
            signerCopy.setVisible(visible);

            signers.add(signerCopy);
        }

        return signers;
    }

    @Override
    public void notification(DocumentInfoDTO documentInfo, String docGUI) throws BusinessException, RuleException, ApiException {
        if (activo) {
            if (documentInfo.getDocStatus() == DocumentStatusEnum.SIGNED) {
                updateDocument(docGUI);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ERROR_NO_ACTIVO);
        }
    }

    private void updateDocument(String docGUI) throws BusinessException, RuleException, ApiException {
        DocumentDTO document = null;
        DocumentDTO documentsReport = null;
        GestionDocumentalCCDTO gestionDocumental = new GestionDocumentalCCDTO();
        List<GestionDocumentalCCDTO> listGestionDocumental = null;

        gestionDocumental.setExternalId(PRE_EXTERNAL_ID + docGUI);
        gestionDocumental.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValue());

        listGestionDocumental = gestionDocumentalCCBusiness.find(gestionDocumental);

        if (listGestionDocumental != null && !listGestionDocumental.isEmpty()) {
            document = signedDocumentsGet(docGUI);

            if (paramDownloadReport) {
                documentsReport = signedDocumentsReportGet(docGUI, paramDefaultLanguage);
            }

            gestionDocumental = listGestionDocumental.get(0);

            // Establezco el fichero asociado al contrato
            gestionDocumental.setFecFichero(new Date());
            gestionDocumental.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValue());

            if (document != null) {
                gestionDocumental.setBinFichero(Base64.getDecoder().decode(document.getDocContent()));
            }

            gestionDocumentalCCBusiness.modify(gestionDocumental);

            if (paramDownloadReport) {
                // Creo el fichero asociado a la evidencia
                gestionDocumental.setName("Report_" + gestionDocumental.getName());

                if (documentsReport != null) {
                    gestionDocumental.setBinFichero(Base64.getDecoder().decode(documentsReport.getDocContent()));
                }

                gestionDocumentalCCBusiness.create(gestionDocumental);
            }

            if (paramDeleteDocument && document != null && (documentsReport != null || paramDownloadReport)) {
                signedDocumentsDelete(docGUI);
            }
        }
    }

    private void iniDocument(String signatureId, String fileName, Long codCliente, Long codAbonado)
            throws BusinessException, RuleException, ApiException {

        GestionDocumentalCCDTO gestionDocumental = new GestionDocumentalCCDTO();
        String[] splitName;
        StringBuilder builder = new StringBuilder();

        gestionDocumental.setExternalId(PRE_EXTERNAL_ID + signatureId);
        gestionDocumental.setCodCliente(codCliente);
        gestionDocumental.setCodAbonado(codAbonado);
        gestionDocumental.setFecFichero(new Date());
        gestionDocumental.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValue());

        splitName = fileName.split("\\.");

        builder.append(splitName[0]);
        builder.append("_");
        builder.append(new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS").format(new Date()));
        builder.append(".");
        builder.append(splitName[1]);

        gestionDocumental.setName(builder.toString());

        gestionDocumentalCCBusiness.create(gestionDocumental);
    }

    @Override
    public boolean isActivo() {
        return activo;
    }

    public void setvIDsignerConnector(VIDsignerConnector vIDsignerConnector) {
        this.vIDsignerConnector = vIDsignerConnector;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }
}
