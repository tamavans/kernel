package es.gossan.kernel.app.it.lleidaNet.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.it.lleidaNet.connector.LleidaNetConnector;
import es.gossan.kernel.app.it.lleidaNet.dto.Constantes;
import es.gossan.kernel.app.it.lleidaNet.dto.DocumentDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.FileDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.LevelDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.RequestGetDocumentDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.RequestGetListConfigDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.RequestStarSignatureDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.ResponseGetDocumentDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.ResponseGetListConfigDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.ResponseStarSignatureDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.SignatoryDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.SignatureDTO;
import es.gossan.kernel.app.it.lleidaNet.dto.SignaturePositionDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LleidaNetBusiness implements IlleidaNetBusiness {

    private static final String RESPONSE_IS_NULL = "response is null";
    private static final String LLEIDA_NET_CONNECTOR_IS_NULL = "lleidaNetConnector is null";

    private LleidaNetConnector lleidaNetConnector;
    private RestTemplate restTemplate;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IMessageMQBusiness messageMQBusiness;
    protected IUtilsMessages utilsMessages;

    private static final String PRE_EXTERNAL_ID = "lleidaNet_";

    @Override
    public List<ConfigDTO> getConfigList() throws BusinessException {
        try {
            if (lleidaNetConnector == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, LLEIDA_NET_CONNECTOR_IS_NULL);

            RequestGetListConfigDTO request = new RequestGetListConfigDTO();
            StringBuilder urlServicice = new StringBuilder(lleidaNetConnector.urlService()).append("/")
                    .append(Constantes.Request.GET_CONFIG_LIST.toLowerCase());
            ResponseGetListConfigDTO response = null;

            request.setRequest(Constantes.Request.GET_CONFIG_LIST);
            request.setUser(lleidaNetConnector.getUser());
            request.setPassword(lleidaNetConnector.getPassword());

            ResponseEntity<ResponseGetListConfigDTO> responseEntity = restTemplate.exchange(urlServicice.toString(), HttpMethod.POST,
                    new HttpEntity<RequestGetListConfigDTO>(request, lleidaNetConnector.header()), ResponseGetListConfigDTO.class);

            response = responseEntity.getBody();

            if (response == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, RESPONSE_IS_NULL);

            if (!response.getCode().equals(Constantes.Response.StatusCode.SUCCESS))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, response.getStatus());

            return response.getConfig();
        } catch (RestClientException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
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

    private List<SignaturePositionDTO> generateSignaturePositionList(String signatoryPositionId) throws BusinessException {
        List<SignaturePositionDTO> signaturePositionList = new ArrayList<>();

        for (int index = 1; index <= 100; index++) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_PAGE + "_" + index);
            if (param != null && StringUtils.isNoneBlank(param.getValor())) {
                SignaturePositionDTO signaturePosition = new SignaturePositionDTO();

                signaturePosition.setPage(param.getValor());

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_X + "_" + index);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    continue;
                }
                signaturePosition.setX(Float.parseFloat(param.getValor()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_Y + "_" + index);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    continue;
                }
                signaturePosition.setY(Float.parseFloat(param.getValor()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_WIDTH + "_" + index);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    signaturePosition.setWidth(30f);
                } else {
                    signaturePosition.setWidth(Float.parseFloat(param.getValor()));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_HEIGHT + "_" + index);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    signaturePosition.setHeight(20f);
                } else {
                    signaturePosition.setHeight(Float.parseFloat(param.getValor()));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_POSITION_ROTATION + "_" + index);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    signaturePosition.setRotation(0);
                } else {
                    signaturePosition.setRotation(Integer.parseInt(param.getValor()));
                }

                signaturePosition.setSignatoryPositionId(signatoryPositionId);

                signaturePositionList.add(signaturePosition);
            } else {
                break;
            }
        }

        return signaturePositionList;
    }

    private SignatureDTO generateSignature(Integer configId, StreamDTO streamContrato, Long codCliente)
            throws BusinessException, RuleException, ApiException {
        SignatureDTO signature = new SignatureDTO();
        ClienteCCDTO cliente = null;
        SignatoryDTO signatory = null;
        List<SignatoryDTO> listSignatory = null;
        LevelDTO level = null;
        List<LevelDTO> listLevel = null;
        FileDTO file = null;
        List<FileDTO> listFile = null;

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        signatory = new SignatoryDTO();
        signatory.setName(cliente.getTxtNombre());
        signatory.setSurname(cliente.getTxtApellido());
        signatory.setPhone(validatePhoneSignatory(cliente));
        signatory.setEmail(validateEmailSignatory(cliente));

        if (StringUtils.isBlank(signatory.getPhone())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_FIELD_TELEFONO1)));
        }

        if (StringUtils.isBlank(signatory.getEmail())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_FIELD_EMAIL)));
        }

        listSignatory = new ArrayList<>();
        listSignatory.add(signatory);

        level = new LevelDTO();
        level.setLevelOrder(0);
        level.setSignatories(listSignatory);

        listLevel = new ArrayList<>();
        listLevel.add(level);

        file = new FileDTO();
        file.setFilename(streamContrato.getName());
        file.setContent(org.apache.commons.codec.binary.Base64.encodeBase64String(streamContrato.getStream()));
        file.setSignaturePosition(this.generateSignaturePositionList(cliente.getId().toString()));

        if (!file.getSignaturePosition().isEmpty()) {
            signatory.setPositionId(cliente.getId().toString());
        }

        listFile = new ArrayList<>();
        listFile.add(file);

        signature.setConfigId(configId);
        signature.setContractId(codCliente.toString());
        signature.setLevel(listLevel);
        signature.setFile(listFile);

        return signature;
    }

    private void createMessageNotificationSignatureNotSigned(String reference) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_NOTIFICACION_FIRMA_NO_FIRMADA_MAILS);
        if (param != null && StringUtils.isNoneBlank(param.getValor())) {
            messageMQBusiness.create(new MessageMQDTO(
                    String.format("{\"%s\": %s, \"%s\": \"%s\"}", ConstantesMQ.AttributesJSON.REFRENCIA, reference,
                            ConstantesMQ.AttributesJSON.DATE_EX, new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.mmm'Z'").format(new Date())),
                    new QueueMQDTO(ConstantesMQ.Queues.LLEIDA_NET_NOTIFICATION_SIGNATURE_NOT_SIGNED)));
        }
    }

    @Override
    public void sign(Integer configId, StreamDTO streamContrato, Long codCliente, Long codAbonado)
            throws BusinessException, RuleException, ApiException {
        try {
            if (lleidaNetConnector == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, LLEIDA_NET_CONNECTOR_IS_NULL);

            RequestStarSignatureDTO request = new RequestStarSignatureDTO();
            StringBuilder urlServicice = new StringBuilder(lleidaNetConnector.urlService()).append("/")
                    .append(Constantes.Request.START_SIGNATURE.toLowerCase());
            ResponseStarSignatureDTO response = null;
            SignatureDTO signature = generateSignature(configId, streamContrato, codCliente);

            request.setRequest(Constantes.Request.START_SIGNATURE);
            request.setUser(lleidaNetConnector.getUser());
            request.setPassword(lleidaNetConnector.getPassword());
            request.setSignature(signature);

            ResponseEntity<ResponseStarSignatureDTO> responseEntity = restTemplate.exchange(urlServicice.toString(), HttpMethod.POST,
                    new HttpEntity<RequestStarSignatureDTO>(request, lleidaNetConnector.header()), ResponseStarSignatureDTO.class);

            response = responseEntity.getBody();

            if (response == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, RESPONSE_IS_NULL);

            if (!response.getCode().equals(Constantes.Response.StatusCode.SUCCESS))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Code: " + response.getCode() + " Status: " + response.getStatus());

            this.iniDocument(response.getSignature().getSignatureId(), signature.getFile().get(0).getFilename(), codCliente, codAbonado);

            this.createMessageNotificationSignatureNotSigned(response.getSignature().getSignatureId());
        } catch (RestClientException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private DocumentDTO getDocument(String signatureId, String fileGroup) throws BusinessException {
        try {
            if (lleidaNetConnector == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, LLEIDA_NET_CONNECTOR_IS_NULL);

            RequestGetDocumentDTO request = new RequestGetDocumentDTO();
            StringBuilder urlServicice = new StringBuilder(lleidaNetConnector.urlService()).append("/")
                    .append(Constantes.Request.GET_DOCUMENT.toLowerCase());
            ResponseGetDocumentDTO response = null;

            request.setRequest(Constantes.Request.GET_DOCUMENT);
            request.setUser(lleidaNetConnector.getUser());
            request.setPassword(lleidaNetConnector.getPassword());
            request.setSignatureId(signatureId); // Este valor es devuelto por el sistema al realizar la llamada a la API START_SIGNATURE.
            request.setFileGroup(fileGroup);

            ResponseEntity<ResponseGetDocumentDTO> responseEntity = restTemplate.exchange(urlServicice.toString(), HttpMethod.POST,
                    new HttpEntity<RequestGetDocumentDTO>(request, lleidaNetConnector.header()), ResponseGetDocumentDTO.class);

            response = responseEntity.getBody();

            if (response == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, RESPONSE_IS_NULL);

            if (!response.getCode().equals(Constantes.Response.StatusCode.SUCCESS))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Code: " + response.getCode() + " Status: " + response.getStatus());

            return response.getDocument();
        } catch (RestClientException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void updateDocument(String signatureId) throws BusinessException, RuleException, ApiException {
        DocumentDTO documentStamp = null;
        DocumentDTO documentEvidence = null;
        GestionDocumentalCCDTO gestionDocumental = new GestionDocumentalCCDTO();
        List<GestionDocumentalCCDTO> listGestionDocumental = null;

        gestionDocumental.setExternalId(PRE_EXTERNAL_ID + signatureId);
        gestionDocumental.setIndEstado(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValue());

        listGestionDocumental = gestionDocumentalCCBusiness.find(gestionDocumental);

        if (listGestionDocumental != null && !listGestionDocumental.isEmpty()) {
            documentStamp = this.getDocument(signatureId, Constantes.FileGroup.SIGNATORY_STAMP);

            if (StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_DESCARGAR_FICHERO_EVIDENCIA))) {
                documentEvidence = this.getDocument(signatureId, Constantes.FileGroup.SIGNATORY_EVIDENCE);
            }

            gestionDocumental = listGestionDocumental.get(0);

            // Establezco el fichero asociado al contrato
            gestionDocumental.setFecFichero(new Date());
            gestionDocumental.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValue());

            if (documentStamp != null && documentStamp.getFile() != null && !documentStamp.getFile().isEmpty()) {
                gestionDocumental.setBinFichero(org.apache.commons.codec.binary.Base64.decodeBase64(documentStamp.getFile().get(0).getContent()));
            }

            gestionDocumentalCCBusiness.modify(gestionDocumental);

            if (StringUtils.isNotBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.LLEIDA_NET_DESCARGAR_FICHERO_EVIDENCIA))) {
                // Creo el fichero asociado a la evidencia
                gestionDocumental.setName("Evidence_" + gestionDocumental.getName());

                if (documentEvidence != null) {
                    gestionDocumental
                            .setBinFichero(org.apache.commons.codec.binary.Base64.decodeBase64(documentEvidence.getFile().get(0).getContent()));
                }

                gestionDocumentalCCBusiness.create(gestionDocumental);
            }
        }

    }

    @Override
    public void notification(NotificationDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getStatus().equalsIgnoreCase(Constantes.Signature.Status.EVIDENCE_GENERATED)) {
            this.updateDocument(dto.getSignatureId());
        }
    }

    public void setLleidaNetConnector(LleidaNetConnector lleidaNetConnector) {
        this.lleidaNetConnector = lleidaNetConnector;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
