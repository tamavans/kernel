package es.gossan.kernel.system.communication.mail.business;

import java.io.IOException;
import java.util.HashMap;
import java.util.Properties;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;
import org.xml.sax.SAXException;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.ProcesoImpresionConfig;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class ConfigMailBusiness implements IConfigMailBusiness {

    private IParamGSBusiness paramGSBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;
    private IEmpresaBIBusiness empresaBIBusiness;
    private IClientesBIBusiness clientesBIBusiness;

    @Override
    public ConfigMailDTO ofGsParam() throws BusinessException {

        ConfigMailDTO configMail = new ConfigMailDTO();

        configMail.setConfig(new HashMap<>());

        ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.HOST, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.PORT, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.USER, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.PASS, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.PROTOCOLO, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_ERROR);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.FROM, paramMail.getValor());
        } else {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                configMail.getConfig().put(Constantes.Mail.Config.FROM, paramMail.getValor());
            }
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.FROM_NAME, paramMail.getValor());
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.REPLY, paramMail.getValor());
        } else {
            configMail.getConfig().put(Constantes.Mail.Config.REPLY, configMail.getConfig().get(Constantes.Mail.Config.FROM));
        }

        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_DEFAULT_ENCODING);
        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
            configMail.getConfig().put(Constantes.Mail.Config.DEFAULT_ENCODING, paramMail.getValor());
        }

        int i = 0;
        String key;

        do {
            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));

            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {

                if (configMail.getProperties() == null) {
                    configMail.setProperties(new Properties());
                }

                key = paramMail.getValor();

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    configMail.getProperties().put(key, paramMail.getValor());
                }
            }

            i++;

        } while (paramMail != null);

        if (configMail.getConfig().isEmpty() && configMail.getProperties() == null) {
            return null;
        } else {
            return configMail;
        }
    }

    @Override
    public ConfigMailDTO ofCliente(long codCliente) throws BusinessException {
        try {
            String txtXmlConfigMail = null;
            ConfigMailDTO configMail = null;

            ClientesBIDTO cliente = clientesBIBusiness.findById(new ClientesBIDTO(codCliente));

            // Buscamos el fichero de configuración mail en la empresa
            if (cliente.getNumSerie() != null && cliente.getNumSerie().getId() != null) {
                cliente.setNumSerie(numSerieBIBusiness.findById(cliente.getNumSerie()));

                if (cliente.getNumSerie().getEmpresa() != null && cliente.getNumSerie().getEmpresa().getId() != null) {
                    cliente.getNumSerie().setEmpresa(empresaBIBusiness.findById(cliente.getNumSerie().getEmpresa()));

                    txtXmlConfigMail = cliente.getNumSerie().getEmpresa().getTxtXmlConfigMail();
                }
            }

            // Buscamos el fichero de configuración mail en la empresa
            if (StringUtils.isBlank(txtXmlConfigMail)) {
                txtXmlConfigMail = catClienteBusiness.obtenerCatCliente(new CATClienteDTO().setCodClienteObject(cliente.getId())).getTxtFichero();
            }

            if (!StringUtils.isBlank(txtXmlConfigMail)) {
                configMail = ofProcesoImpresion(txtXmlConfigMail);
            }

            return configMail;
        } catch (ParserConfigurationException | IOException | SAXException | RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public ConfigMailDTO ofProcesoImpresion(@Nullable String xmlFile) throws ParserConfigurationException, IOException, SAXException {
        PIConfigDTO piConfig;
        piConfig = ProcesoImpresionConfig.parser.obtenerDatos(xmlFile);

        if (piConfig.getControl() != null && !piConfig.getControl().isEmpty()) {
            return ofProcesoImpresion(piConfig);
        }

        return null;
    }

    @Override
    @Nullable
    public ConfigMailDTO ofProcesoImpresion(@Nullable PIConfigDTO piConfig) {
        if (piConfig == null)
            return null;

        ConfigMailDTO configMail = new ConfigMailDTO();
        configMail.setConfig(new HashMap<>());

        for (FieldItemDTO i : piConfig.getControl()) {

            if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {

                if (configMail.getProperties() == null) {
                    configMail.setProperties(new Properties());
                }

                configMail.getProperties().put(StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                        i.getValue());
            } else {
                configMail.getConfig().put(i.getName(), i.getValue());
            }
        }

        if (configMail.getConfig().isEmpty() && configMail.getProperties() == null) {
            return null;
        } else {
            return configMail;
        }
    }

    @Override
    public ConfigMailDTO ofSystem() throws BusinessException {
        ConfigMailDTO configMail = new ConfigMailDTO();

        // configMail.setConfig(new HashMap<>());
        //
        // ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.HOST, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.PORT, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.USER, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.PASS, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.PROTOCOLO, paramMail.getValor());
        // }
        //
        // paramMail = GosSystemEnum.instance.value(GosSystemEnum.MAIL_FROM);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.FROM, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.FROM_NAME, paramMail.getValor());
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.REPLY, paramMail.getValor());
        // } else {
        // configMail.getConfig().put(Constantes.Mail.Config.REPLY, configMail.getConfig().get(Constantes.Mail.Config.FROM));
        // }
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_DEFAULT_ENCODING);
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getConfig().put(Constantes.Mail.Config.DEFAULT_ENCODING, paramMail.getValor());
        // }
        //
        // int i = 0;
        // String key;
        //
        // do {
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));
        //
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        //
        // if (configMail.getProperties() == null) {
        // configMail.setProperties(new Properties());
        // }
        //
        // key = paramMail.getValor();
        //
        // paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
        // if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
        // configMail.getProperties().put(key, paramMail.getValor());
        // }
        // }
        //
        // i++;
        //
        // } while (paramMail != null);

        if (configMail.getConfig().isEmpty() && configMail.getProperties() == null) {
            return null;
        } else {
            return configMail;
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }
}
