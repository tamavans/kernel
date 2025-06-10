package es.gossan.kernel.app.re.informes.business;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.BadElementException;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.AcroFields;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfSignatureAppearance;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PushbuttonField;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ContratosREMailDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.SignatureDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ContratoREBusiness implements IContratoREBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ContratoREBusiness.class);

    private static final long serialVersionUID = 5563904132196881671L;

    private static class RequestBodyContrato {
        private SignatureDTO signature;
        private List<Long> codAbonados; // Al solicita la generación del contrato por el cliente permite filtrar por los códigos de abonados indicados

        @SuppressWarnings("unused")
        RequestBodyContrato() {
        }

        RequestBodyContrato(SignatureDTO signature, List<Long> codAbonados) {
            this.signature = signature;
            this.codAbonados = codAbonados;
        }

        @SuppressWarnings("unused")
        public SignatureDTO getSignature() {
            return signature;
        }

        @SuppressWarnings("unused")
        public void setSignature(SignatureDTO signature) {
            this.signature = signature;
        }

        @SuppressWarnings("unused")
        public List<Long> getCodAbonados() {
            return codAbonados;
        }

        @SuppressWarnings("unused")
        public void setCodAbonados(List<Long> codAbonados) {
            this.codAbonados = codAbonados;
        }
    }

    private transient IContextApp contextApp;
    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private transient IReportingBusiness reportingBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private transient IMailBusiness mailBusiness;
    private transient IUtilsMessages utilsMessages;

    private ObjectMapper mapper;

    public void init() {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Include.NON_NULL);
    }

    @Override
    public StreamDTO imprimeContrato(ContratoREDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            StreamDTO stream = null;
            ObjectMapper omapper = new ObjectMapper();

            if (dto.getCodCliente() != null && !StringUtils.isBlank(dto.getContrato())) {
                stream = new StreamDTO();

                clienteCCBusiness.comprobarDominio(new ClienteCCDTO(dto.getCodCliente()));

                String urlGosResources = paramGSBusiness.obtenerValor(FinalParamGSEnum.SERVICIOS_EXTERNOS);

                ParamGSDTO paramContrato = paramGSBusiness.obtenerParametro(dto.getContrato());

                if (paramContrato != null) {
                    if (paramContrato.getItipo().intValue() == Constantes.ImpresionContratoTipo.INFORME) {
                        ReportingDTO reportingDto = new ReportingDTO();
                        Map<String, String> paramQuery = UtilsEnum.instance.getQueryMap(paramContrato.getValor());

                        reportingDto.setFieldItem(new ArrayList<>());
                        reportingDto.getFieldItem().add(new FieldItemDTO(FieldTypeParser.ENTERO,
                                Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase(), dto.getCodCliente().toString()));

                        if (dto.getSignature() != null && dto.getSignature().getBase64() != null) {
                            reportingDto.getFieldItem().add(new FieldItemDTO(Constantes.ImpresionContratoParam.FIRMA_IMG.toUpperCase(),
                                    new ByteArrayInputStream(Base64.getDecoder().decode(dto.getSignature().getBase64()))));
                        }

                        if (dto.getSignature() != null && dto.getSignature().getText() != null) {
                            reportingDto.getFieldItem().add(new FieldItemDTO(FieldTypeParser.TEXTO,
                                    Constantes.ImpresionContratoParam.FIRMA_TXT.toUpperCase(), dto.getSignature().getText()));
                        }

                        reportingDto.setTipo(TipoReportingEnum.PDF);
                        reportingDto.setName(paramQuery.get(Constantes.ImpresionContratoParam.INFORME));

                        stream = reportingBusiness.generarInforme(reportingDto);

                        if (stream != null) {
                            if (!StringUtils.isBlank(dto.getName())) {
                                if (dto.getName().toLowerCase().endsWith(TipoReportingEnum.PDF.getExtension())) {
                                    stream.setName(dto.getName());
                                } else {
                                    stream.setName(dto.getName() + TipoReportingEnum.PDF.getExtension());
                                }
                            } else {
                                if (paramQuery.get(Constantes.ImpresionContratoParam.NAME) != null) {
                                    if (paramQuery.get(Constantes.ImpresionContratoParam.NAME).toLowerCase()
                                            .endsWith(TipoReportingEnum.PDF.getExtension())) {
                                        stream.setName(paramQuery.get(Constantes.ImpresionContratoParam.NAME));
                                    } else {
                                        stream.setName(paramQuery.get(Constantes.ImpresionContratoParam.NAME) + TipoReportingEnum.PDF.getExtension());
                                    }
                                } else {
                                    stream.setName("C" + dto.getCodCliente() + TipoReportingEnum.PDF.getExtension());
                                }
                            }
                        }
                    } else {
                        if (!StringUtils.isAllBlank(urlGosResources) && !StringUtils.isBlank(paramContrato.getValor())) {

                            StringBuilder urlBuilder = new StringBuilder(urlGosResources).append(paramContrato.getValor())
                                    .append("&" + Constantes.ImpresionContratoParam.COD + "=").append(dto.getCodCliente());
                            if (dto.getCodSecCliente() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.SEC + "=").append(dto.getCodSecCliente());
                            if (dto.getCodAbonado() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.ABID + "=").append(dto.getCodAbonado());
                            if (dto.getCodSecAbonado() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.ABSEQ + "=").append(dto.getCodSecAbonado());

                            if (StringUtils.isBlank(dto.getUser())) {
                                GosUserDTO user = contextApp.getUser();
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.USER + "=")
                                        .append(URLEncoder.encode(user.getPersonalName(), StandardCharsets.UTF_8));
                            } else {
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.USER + "=")
                                        .append(URLEncoder.encode(dto.getUser(), StandardCharsets.UTF_8));
                            }

                            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, new HashMap<>(), urlBuilder.toString(),
                                    omapper.writeValueAsString(new RequestBodyContrato(dto.getSignature(), dto.getCodAbonados())),
                                    ContentType.APPLICATION_JSON);

                            if (response != null && response.getEntity() != null && response.getCode() == HttpStatus.SC_OK) {
                                stream = new StreamDTO();
                                if (!StringUtils.isBlank(dto.getName())) {
                                    if (dto.getName().toLowerCase().endsWith(TipoReportingEnum.PDF.getExtension())) {
                                        stream.setName(dto.getName());
                                    } else {
                                        stream.setName(dto.getName() + TipoReportingEnum.PDF.getExtension());
                                    }
                                } else {
                                    stream.setName("C" + dto.getCodCliente() + TipoReportingEnum.PDF.getExtension());
                                }

                                stream.setStream(HTTPUtils.client.readResponseByte(response));
                                stream.setContentType(Constantes.ContentType.APPLICATION_PDF);
                            }
                        }
                    }

                    if (stream != null && dto.getAlmacenar()) {
                        GestionDocumentalCCDTO gestionDocumentalCCDTO = new GestionDocumentalCCDTO();
                        String[] splitName;
                        StringBuilder builder = new StringBuilder();

                        gestionDocumentalCCDTO.setBinFichero(stream.getStream());
                        gestionDocumentalCCDTO.setCodCliente(dto.getCodCliente());
                        gestionDocumentalCCDTO.setCodAbonado(dto.getCodAbonado());
                        gestionDocumentalCCDTO.setFecFichero(new Date());

                        splitName = stream.getName().split("\\.");

                        builder.append(splitName[0]);
                        builder.append("_");
                        builder.append(new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS").format(new Date()));
                        builder.append(".");
                        builder.append(splitName[1]);

                        gestionDocumentalCCDTO.setName(builder.toString());
                        gestionDocumentalCCDTO.setTipo(paramGSBusiness.obtenerValor(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO));

                        gestionDocumentalCCBusiness.create(gestionDocumentalCCDTO);

                        if (!StringUtils.isBlank(dto.getEmail())) {
                            ContratosREMailDTO contratosREMailDTO = new ContratosREMailDTO();

                            contratosREMailDTO.setCodCliente(dto.getCodCliente());
                            contratosREMailDTO.setMail(dto.getEmail());
                            contratosREMailDTO.setSubject(paramGSBusiness.obtenerValor(FinalParamGSEnum.NOMBRE_EMPRESA));
                            contratosREMailDTO.setBody(stream.getName());
                            contratosREMailDTO.setStream(stream);

                            send(contratosREMailDTO);
                        }
                    }
                }
            }

            return stream;
        } catch (JsonProcessingException | GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void send(ContratosREMailDTO mailRequest) throws RuleException, BusinessException {

        if (StringUtils.isBlank(mailRequest.getSubject()) || StringUtils.isBlank(mailRequest.getBody()) || StringUtils.isBlank(mailRequest.getMail())
                || mailRequest.getStream() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        Map<String, String> param = new HashMap<>();
        param.put("body", mailRequest.getBody());

        MailDTO mdto = new MailDTO();
        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL);
        if (p != null && !StringUtils.isBlank(p.getValor())) {
            mdto.setTemplate(new FileDTO(p.getValor()));
        } else {
            mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_DISK_ENVIO_GESTOR_DOCUMENTAL));
        }
        mdto.setSubject(mailRequest.getSubject());

        String[] listMail = UtilsEnum.instance.tokenizer(mailRequest.getMail());
        if (listMail != null && listMail.length > 0) {
            mdto.setMails(new ArrayList<>());
            for (String sm : listMail) {
                if (EmailValidator.instance.validarMail(sm)) {
                    mdto.getMails().add(sm);
                }
            }
        }

        FileDTO adjunto = new FileDTO();
        adjunto.setName(mailRequest.getStream().getName());
        adjunto.setData(mailRequest.getStream().getStream());

        mdto.setParamsTemplate(param);
        mdto.setAttachements(Collections.singletonList(adjunto));

        try {
            mailBusiness.configFromCliente(mailRequest.getCodCliente());
            mailBusiness.sendMail(mdto);
        } catch (ApiMailException | BusinessMailException mge) {
            logger.error(mge.getMessage(), mge);
        }
    }

    @Override
    public StreamDTO firmarContratoDisco(byte[] content, String contentType, String fileName, ContratoREDTO contrato)
            throws BusinessException, RuleException, ApiException {
        try {
            GestionDocumentalCCDTO gestionDocumentalCCDTO = new GestionDocumentalCCDTO();
            GestionDocumentalMailDTO gestionDocumentalMailDTO = new GestionDocumentalMailDTO();
            String[] splitName;
            StringBuilder builder = new StringBuilder();

            // Firmo el PDF
            StreamDTO stream = firmarPDF(new StreamDTO(content, contentType, fileName), contrato.getSignature());

            // Subo el PDF a la gestión documental
            if (contrato.getAlmacenar()) {
                gestionDocumentalCCDTO.setBinFichero(stream.getStream());
                gestionDocumentalCCDTO.setCodCliente(contrato.getCodCliente());
                gestionDocumentalCCDTO.setCodAbonado(contrato.getCodAbonado());
                gestionDocumentalCCDTO.setFecFichero(new Date());

                splitName = stream.getName().split("\\.");

                builder.append(splitName[0]);
                builder.append("_");
                builder.append(new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS").format(new Date()));
                builder.append(".");
                builder.append(splitName[1]);

                gestionDocumentalCCDTO.setName(builder.toString());

                if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO) != null) {
                    gestionDocumentalCCDTO
                            .setTipo(paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO).getValor());
                }

                gestionDocumentalCCDTO = gestionDocumentalCCBusiness.create(gestionDocumentalCCDTO);

                // Envío por mail el PDF
                if (contrato.getEmail() != null) {

                    gestionDocumentalMailDTO.setMail(contrato.getEmail());
                    gestionDocumentalMailDTO.setSubject(paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA).getValor());
                    gestionDocumentalMailDTO.setBody(stream.getName());
                    gestionDocumentalMailDTO.setDoc(gestionDocumentalCCDTO);

                    gestionDocumentalCCBusiness.sendFile(gestionDocumentalMailDTO);
                }
            }

            return stream;
        } catch (IOException | DocumentException | UnrecoverableKeyException | KeyStoreException | NoSuchAlgorithmException
                | CertificateException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private StreamDTO firmarPDF(StreamDTO pdf, SignatureDTO signature) throws IOException, DocumentException, UnrecoverableKeyException,
            BusinessException, KeyStoreException, NoSuchAlgorithmException, CertificateException {
        PdfReader pdfReader;
        PdfStamper pdfStamper;
        ByteArrayOutputStream buffer;
        AcroFields form;

        buffer = new ByteArrayOutputStream();

        pdfReader = new PdfReader(pdf.getStream());

        pdfStamper = pdfStamperForBloqueo(pdfReader, buffer);

        form = pdfStamper.getAcroFields();

        setIcoButtom(form, "FIRMA_IMG", base64DecodeToImage(signature.getBase64()));

        form.setField("FIRMA_TXT", signature.getText());

        pdfStamper.close();

        pdf.setStream(buffer.toByteArray());

        return pdf;
    }

    private PdfStamper pdfStamperForBloqueo(PdfReader pdfReader, ByteArrayOutputStream buffer) throws BusinessException, DocumentException,
            IOException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, CertificateException {
        PdfStamper pdfStamper = null;

        ParamGSDTO certificadoPath = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PATH);

        if (certificadoPath != null && StringUtils.isNotBlank(certificadoPath.getValor())) {

            ParamGSDTO certificadoPass = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PASS);

            if (certificadoPass == null || StringUtils.isBlank(certificadoPass.getValor()))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "Falta parámetro " + FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PASS.name());

            pdfStamper = PdfStamper.createSignature(pdfReader, buffer, '?');
            firmarConCertificadoPFX(pdfStamper, certificadoPath.getValor(), certificadoPass.getValor());
        }

        if (pdfStamper == null)
            pdfStamper = new PdfStamper(pdfReader, buffer);

        pdfStamper.setEncryption(null, null, PdfWriter.ALLOW_SCREENREADERS | PdfWriter.ALLOW_PRINTING | PdfWriter.ALLOW_COPY,
                PdfWriter.ENCRYPTION_AES_128);

        pdfStamper.setFormFlattening(true);

        return pdfStamper;
    }

    /**
     * Establece el icono de un botón
     * 
     * @param pForm
     * @param pField
     * @param pImage
     * @throws IOException
     * @throws DocumentException
     */
    private void setIcoButtom(AcroFields pForm, String pField, Image pImage) throws IOException, DocumentException {
        PushbuttonField ad;

        String vField = pField;
        Integer vIndex = 0;

        while ((ad = pForm.getNewPushbuttonFromField(vField)) != null) {
            ad.setLayout(PushbuttonField.LAYOUT_ICON_ONLY);
            ad.setProportionalIcon(true);
            ad.setImage(pImage);
            pForm.replacePushbuttonField(vField, ad.getField());

            vIndex++;
            vField = pField + vIndex.toString();
        }
    }

    private Image base64DecodeToImage(String pBase64) throws IOException, BadElementException {
        BufferedImage vImage = null;
        byte[] vImageByte;
        ByteArrayInputStream vImputStream;

        vImageByte = Base64.getDecoder().decode(pBase64);

        vImputStream = new ByteArrayInputStream(vImageByte);

        vImage = ImageIO.read(vImputStream);

        vImputStream.close();

        return Image.getInstance(Toolkit.getDefaultToolkit().createImage(vImage.getSource()), null);
    }

    private void firmarConCertificadoPFX(PdfStamper pStamper, String pPathCertificado, String pClavePrivada)
            throws KeyStoreException, UnrecoverableKeyException, NoSuchAlgorithmException, CertificateException, IOException {
        KeyStore vKeyStore;
        String vAlias;
        PrivateKey vPrivateKey;
        Certificate[] vCertificateChain;
        PdfSignatureAppearance vSignatureAppearence;

        vKeyStore = KeyStore.getInstance("pkcs12");
        vKeyStore.load(new FileInputStream(pPathCertificado), pClavePrivada.toCharArray());
        vAlias = vKeyStore.aliases().nextElement();
        vPrivateKey = (PrivateKey) vKeyStore.getKey(vAlias, pClavePrivada.toCharArray());
        vCertificateChain = vKeyStore.getCertificateChain(vAlias);

        vSignatureAppearence = pStamper.getSignatureAppearance();
        vSignatureAppearence.setCrypto(vPrivateKey, vCertificateChain, null, PdfSignatureAppearance.WINCER_SIGNED);
        vSignatureAppearence.setReason("Firma PKCS12");
        vSignatureAppearence.setLocation("Imaginanet");

        // Añade la firma visible. Podemos comentarla para que no sea visible.
        // vSignatureAppearence.setVisibleSignature(new Rectangle(0, 0, 500, 50), 1, null)
    }

    public static Logger getLogger() {
        return logger;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
