package es.gossan.kernel.app.cc.clientes.business;

import java.io.File;
import java.net.FileNameMap;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import jakarta.activation.MimetypesFileTypeMap;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GestionDocumentalCCBusiness extends AdapterBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper>
        implements IGestionDocumentalCCBusiness {

    private static final long serialVersionUID = 1991198278135954896L;
    private static final Logger logger = LoggerFactory.getLogger(GestionDocumentalCCBusiness.class);

    @Autowired
    private transient IContextApp contextApp;

    private ILogCCBusiness logCCBusiness;
    private transient IMailBusiness mailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private transient IGestionDocumentalFactory gestionDocumentalFactory;

    private transient IGestionDocumentalStrategy strategy = null;

    @Override
    public void init() {
        try {
            strategy = gestionDocumentalFactory.getStrategy();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void beforeCreate(GestionDocumentalCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsuario(user.getUsername());
        }

        if (dto.getIndEstado() == null) {
            dto.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValue());
        }
    }

    @Override
    protected void afterCreate(GestionDocumentalCCDTO dto, GestionDocumentalCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getBinFichero() != null) {
            strategy.persistFile(dto);
        }
    }

    @Override
    protected void afterModify(GestionDocumentalCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        if (dto.getBinFichero() != null) {
            if (strategy.exists(dto)) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_ERROR_MODIFICAR_FICHERO));
            } else {
                strategy.persistFile(dto);
            }
        }

    }

    @Override
    protected void afterDelete(GestionDocumentalCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        strategy.deleteFile(dto);

        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + dto.getCodCliente() + "] ");
        log.setTxtOperacion(ILogCCBusiness.OPERACION.BORRAR_DOCUMENTO.name());
        log.setClass(GestionDocumentalCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Override
    public void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException, ApiException {
        if (dto == null || dto.getId() == null || dto.getIndEstado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().modificarEstado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        try {
            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(String.valueOf(dto.getId()));
            log.setDescription("Documento [ id:" + dto.getId() + " ; estado: " + dto.getIndEstado() + " ] ");
            log.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR_ESTADO_DOCUMENTO.name());
            log.setClass(GestionDocumentalCCBusiness.class);
            logCCBusiness.create(log);
        } catch (RuleException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void beforeModify(GestionDocumentalCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    public List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            return getDao().obtenerComboTipos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().cambioCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validar(GestionDocumentalCCDTO dto) throws RuleException, BusinessException {
        if (dto.getCodCliente() == null && dto.getCodCliente().longValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Falta el código de cliente.");
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_VAL_NOMBRE));
        }

        dto.setFecFichero(new Date());
    }

    @Override
    public StreamDTO getFile(GestionDocumentalCCDTO dto) {
        if (dto != null && dto.getId() != null) {
            try {
                if (StringUtils.isBlank(dto.getName())) {
                    dto = findById(dto);
                }

                if (dto.getBinFichero() == null || dto.getBinFichero().length == 0) {
                    dto.setBinFichero(strategy.readFile(dto));
                }

                return new StreamDTO(dto.getBinFichero(), getContentTypeFromFilename(dto.getName()), dto.getName());
            } catch (Exception e) {
                dto.setBinFichero(null);
                logger.error(UtilsEnum.instance.toStringObject(dto), e);
            }
        }
        return null;
    }

    private String getContentTypeFromFilename(String filename) {
        File file = new File(filename);

        FileNameMap fileNameMap = URLConnection.getFileNameMap();
        String mimeType = fileNameMap.getContentTypeFor(file.getName());

        if (StringUtils.isBlank(mimeType)) {
            MimetypesFileTypeMap fileTypeMap = new MimetypesFileTypeMap();
            mimeType = fileTypeMap.getContentType(file.getName());
        }

        return mimeType;
    }

    @Override
    public void sendFile(GestionDocumentalMailDTO mailRequest) throws RuleException, ApiException, BusinessException {
        StreamDTO stream = null;

        if (StringUtils.isBlank(mailRequest.getSubject()) || StringUtils.isBlank(mailRequest.getBody()) || StringUtils.isBlank(mailRequest.getMail())
                || mailRequest.getDoc() == null || mailRequest.getDoc().getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));

        stream = getFile(new GestionDocumentalCCDTO(mailRequest.getDoc().getId()));

        if (stream == null || stream.getStream() == null)
            throw new RuleException("Fichero no encontrado.");

        Map<String, String> param = new HashMap<>();
        param.put("body", mailRequest.getBody());

        MailDTO mdto = new MailDTO();
        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL);
        if (p != null && !StringUtils.isBlank(p.getValor())) {
            mdto.setTemplate(p.getValor());
        } else {
            mdto.setTemplate(MailBusiness.TEMPLATE_DISK_ENVIO_GESTOR_DOCUMENTAL);
        }
        mdto.setSubject(mailRequest.getSubject());

        String[] listMail = StringUtils.split(StringUtils.replace(mailRequest.getMail(), ",", ";"), ";");
        if (listMail != null && listMail.length > 0) {
            mdto.setMails(new ArrayList<>());
            for (String sm : listMail) {
                if (EmailValidator.instance.validarMail(sm)) {
                    mdto.getMails().add(sm);
                }
            }
        }
        AttachementDTO adjunto = new AttachementDTO();
        if (!StringUtils.isBlank(mailRequest.getDoc().getName())) {
            adjunto.setName(mailRequest.getDoc().getName());
        } else {
            adjunto.setName(stream.getName());
        }
        adjunto.setData(stream.getStream());
        mdto.setParamsTemplate(param);
        mdto.setAttachements(Collections.singletonList(adjunto));
        try {
            mailBusiness.config(mailRequest.getCodCliente());
            mailBusiness.sendMail(mdto);
        } catch (MailGosException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<GestionDocumentalCCDTO> obtenerDocumentosMigracion(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerDocumentosMigracion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean existsFile(GestionDocumentalCCDTO dto) throws BusinessException {
        return strategy.exists(dto);
    }

    @Override
    public byte[] getBytesFile(GestionDocumentalCCDTO dto) {
        if (dto != null && dto.getId() != null) {
            try {
                return strategy.readFile(dto);
            } catch (Exception e) {
                dto.setBinFichero(null);
                logger.error(UtilsEnum.instance.toStringObject(dto), e);
            }
        }
        return new byte[0];
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(GestionDocumentalCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setGestionDocumentalFactory(IGestionDocumentalFactory gestionDocumentalFactory) {
        this.gestionDocumentalFactory = gestionDocumentalFactory;
    }

    public IGestionDocumentalFactory getGestionDocumentalFactory() {
        return gestionDocumentalFactory;
    }

    public void setStrategy(IGestionDocumentalStrategy strategy) {
        this.strategy = strategy;
    }
}