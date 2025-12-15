package es.gossan.kernel.core.mail.business;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import lombok.Setter;

public class RecoverPassMailBusiness implements IRecoverPassMailBusiness {

    private static final String FORMAT_PLANTILLA_LOCALE = "%s_%s";

    @Setter
    private IClienteCCBusiness clienteCCBusiness;
    @Setter
    private IParamGSBusiness paramGSBusiness;
    @Setter
    private IMailBusiness mailBusiness;
    @Setter
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    @Setter
    private PasswordEncoder passwordEncoder;
    @Setter
    private IUtilsMessages utilsMessages;
    @Setter
    private INumSerieBIBusiness numSerieBIBusiness;
    @Setter
    private IEmpresaBIBusiness empresaBIBusiness;

    @Override
    public void sendMail(long codCliente) throws BusinessException, RuleException, ApiException, ApiMailException, BusinessMailException {
        ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));

        if (StringUtils.isBlank(cliente.getTxtEmail()))
            throw new RuleException(ClassIdEnum.CLASS_RECOVER_PASS_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_FIELD_EMAIL);

        if (StringUtils.isBlank(cliente.getTxtUsuarioWeb()))
            throw new RuleException(ClassIdEnum.CLASS_RECOVER_PASS_MAIL_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CC_CLIENTES_FIELD_TX_TUSUARIO_WEB);

        MailDTO mailDto = new MailDTO();

        mailDto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(cliente.getTxtEmail())));

        cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));

        String idioma = clienteAtributoCCBusiness.obtenerIdiomaCliente(cliente);

        mailDto.setSubject(getSubject(idioma));
        mailDto.setTemplate(getTemplate(idioma));
        mailDto.setParamsTemplate(getParamsTemplate(cliente));

        // Codifico la contraseña y almaceno.
        cliente.setTxtPasswordWeb(passwordEncoder.encode(cliente.getTxtPasswordWeb()));
        clienteCCBusiness.modify(cliente);

        // Envío mail al cliente con la nueva contraseña.
        mailBusiness.configFromCliente(cliente.getId());
        mailBusiness.sendMail(mailDto);
    }

    private Map<String, String> getParamsTemplate(ClienteCCDTO cliente) throws BusinessException {
        Map<String, String> paramsTemplate = new HashMap<>();

        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_NAME, cliente.getName());
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_COD_CLIENTE, StringUtils.trim(String.valueOf(cliente.getId())));
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_PASSWD, StringUtils.trim(cliente.getTxtPasswordWeb()));
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_USER, StringUtils.trim(cliente.getTxtUsuarioWeb()));
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_DATE,
                (new SimpleDateFormat(Constantes.DateFormat.EU_DATE)).format(new Date()));
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_YEAR, (new SimpleDateFormat("yyyy")).format(new Date()));
        paramsTemplate.put(Constantes.Mail.Templates.RecuperarPass.BODY_KEY_COMPANY, getCompany(cliente));

        return paramsTemplate;
    }

    private FileDTO getTemplate(String idioma) throws BusinessException {
        ParamGSDTO param = paramGSBusiness
                .obtenerParametro(String.format(FORMAT_PLANTILLA_LOCALE, FinalParamGSEnum.PLANTILLA_RECUPERAR_PASS, idioma));
        if (param == null || StringUtils.isBlank(param.getValor())) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_RECUPERAR_PASS);
        }

        if (param != null && !StringUtils.isBlank(param.getValor())) {
            return new FileDTO(param.getValor());
        } else {
            if (idioma.equals(Constantes.Languages.SPANISH)) {
                return new FileDTO(Constantes.Mail.Templates.RecuperarPass.FILE);
            } else {
                return new FileDTO(Constantes.Mail.Templates.RecuperarPass.FILE.replace(".vm", "_" + idioma + ".vm"));
            }
        }
    }

    private String getSubject(String idioma) throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(String.format(FORMAT_PLANTILLA_LOCALE, FinalParamGSEnum.ASUNTO_RECUPERAR_PASS, idioma));
        if (param == null || StringUtils.isBlank(param.getValor())) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASUNTO_RECUPERAR_PASS);
        }

        if (param != null && !StringUtils.isBlank(param.getValor())) {
            return StringUtils.trim(param.getValor());
        } else {
            return utilsMessages.getMessageLocale(idioma, FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BUSINESS_RECOVER_PASS_MAIL_BUSINESS_SUBJECT);
        }
    }

    private String getCompany(ClienteCCDTO cliente) throws BusinessException {
        try {
            String company = null;

            if (cliente.getNumSerie() != null && cliente.getNumSerie().getId() != null) {
                company = empresaBIBusiness.findById(numSerieBIBusiness.findById(cliente.getNumSerie()).getEmpresa()).getName();
            } else {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    company = StringUtils.trim(param.getValor());
            }

            return company;
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
