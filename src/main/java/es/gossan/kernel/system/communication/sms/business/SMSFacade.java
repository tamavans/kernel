package es.gossan.kernel.system.communication.sms.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.dto.app.cc.sms.TipoProveedorSMS;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SMSFacade implements ISMSFacade {

    private IParamGSBusiness paramGSBusiness;
    private IUtilsMessages utilsMessages;

    public SMSFacade() {
        // No hacemos nada
    }

    public void init() {
        // No hacemos nada
    }

    public void enviarSMS(SMSDTO smsdto) throws BusinessException, RuleException {
        IProveedorSMS proveedor = null;

        if (smsdto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        if (StringUtils.isBlank(smsdto.getDestinatario()) || !UtilsEnum.instance.esTelefonoMovil(smsdto.getDestinatario())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_DESTINATARIO));
        }
        if (StringUtils.isBlank(smsdto.getMensaje())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_VAL_MENSAJE));
        }
        if (smsdto.getTipo() == null) {
            // mirar en gsPAram
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMS_PROVEEDOR);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                smsdto.setTipo(TipoProveedorSMS.fromValue(param.getValor()));
            } else {
                // Añadir el resto de tipos
                smsdto.setTipo(TipoProveedorSMS.BULKSMS);
            }
        }
        proveedor = obtenerProveedor(smsdto.getTipo());

        if (proveedor != null) {
            proveedor.enviarSMS(smsdto.getDestinatario(), smsdto.getMensaje(), smsdto.isCertificado());
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    public SMSDTO consultaCreditos() throws BusinessException, RuleException {
        IProveedorSMS proveedor = null;
        SMSDTO smsdto = new SMSDTO();

        // mirar en gsPAram
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMS_PROVEEDOR);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            smsdto.setTipo(TipoProveedorSMS.fromValue(param.getValor()));
        } else {
            // Añadir el resto de tipos
            smsdto.setTipo(TipoProveedorSMS.BULKSMS);
        }
        proveedor = obtenerProveedor(smsdto.getTipo());

        if (proveedor != null) {
            smsdto.setResultadoConsulta(proveedor.consultaCreditos());
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        return smsdto;
    }

    private IProveedorSMS obtenerProveedor(TipoProveedorSMS tipo) throws BusinessException {
        ParamGSDTO param = null;
        IProveedorSMS proveedor = null;
        switch (tipo) {
            case BULKSMS: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String urlConsulta = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BULK_SMS_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }
                proveedor = new BulkSMS(user, pass, urlEnvio, urlConsulta);
            }
                break;

            case MENSATEK: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String urlConsulta = null;
                String remitente = null;
                String report = null;
                String mailReport = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_PASS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_REMITENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    remitente = param.getValor();
                } else {
                    remitente = "";
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_MAIL_REPORT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mailReport = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSATEK_REPORT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    report = param.getValor();
                } else {
                    report = "1";
                }

                proveedor = new MensatekSMS(user, pass, urlEnvio, urlConsulta, remitente, mailReport, report);
            }
                break;

            case ESENDEX: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String account = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ESENDEX_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ESENDEX_PASS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ESENDEX_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ESENDEX_ACCOUNT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    account = param.getValor();
                }

                proveedor = new EsendexSMS(user, pass, urlEnvio, account);
            }
                break;

            case GNOKII: {
                String queryString = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GNOKIISMSD_SMS_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    queryString = param.getValor();
                }

                proveedor = new GNokiiSMS(queryString);
            }
                break;

            case GAMMU: {
                String queryString = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GAMMU_SMS_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    queryString = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GAMMU_CREATOR_ID);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    proveedor = new GammuSMS(queryString, StringUtils.trim(param.getValor()));
                } else {
                    proveedor = new GammuSMS(queryString);
                }
            }
                break;

            case LLEIDANET: {
                String url = null;
                String user = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_SMS_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    url = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_PASS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    LleidanetSMS llsms = new LleidanetSMS(user, param.getValor(), url, utilsMessages);
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_CMAIL);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setCmail(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_CTIPO);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setCtipo(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_CLANG);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setClang(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_CID);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setCid(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_CNAME);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setCname(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDANET_SRC);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        llsms.setSrc(param.getValor());
                    proveedor = llsms;
                }
            }
                break;

            case TXTLOCAL: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String urlConsulta = null;
                String remitente = null;
                String apiKey = null;
                Boolean test;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_REMITENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    remitente = param.getValor();
                } else {
                    remitente = "";
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_APIKEY);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    apiKey = param.getValor();
                } else {
                    apiKey = "";
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXTLOCAL_SMS_TEST);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    test = true;
                } else {
                    test = false;
                }

                proveedor = new TxtlocalSMS(user, pass, urlEnvio, urlConsulta, remitente, apiKey, test);
            }
                break;

            case XTRATELECOM: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String urlConsulta = null;
                String remitente = null;
                String mail = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_REMITENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    remitente = param.getValor();
                } else {
                    remitente = "";
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.XTRATELECOM_SMS_MAIL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mail = param.getValor();
                }

                proveedor = new XtraTelecomSMS(user, pass, urlEnvio, urlConsulta, remitente, mail);
            }
                break;

            case AIRENETWORKS: {
                String user = null;
                String pass = null;
                String urlEnvio = null;
                String urlConsulta = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRENETWORKS_SMS_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRENETWORKS_SMS_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pass = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRENETWORKS_SMS_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRENETWORKS_SMS_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }

                proveedor = new AireNetworksSMS(user, pass, urlEnvio, urlConsulta);
            }
                break;

            case SMSUP: {
                String apiKey = null;
                String nombreProveedor = null;
                String urlEnvio = null;
                String urlConsulta = null;

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMSUP_SMS_APIKEY);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    apiKey = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMSUP_SMS_NOMBRE_PROVEEDOR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    nombreProveedor = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMSUP_SMS_URL_ENVIO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlEnvio = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SMSUP_SMS_URL_CONSULTA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConsulta = param.getValor();
                }

                proveedor = new SmsUpSMS(apiKey, nombreProveedor, urlEnvio, urlConsulta);
            }
                break;

            default:
                break;
        }
        return proveedor;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
