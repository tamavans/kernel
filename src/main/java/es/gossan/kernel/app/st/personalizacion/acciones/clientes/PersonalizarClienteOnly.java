package es.gossan.kernel.app.st.personalizacion.acciones.clientes;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.ra.alarmas.TiposAlarmasEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.st.personalizacion.acciones.IAccionesEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PersonalizarClienteOnly implements IAccionesEntidades<ClienteCCDTO> {

    private static final Logger logger = LoggerFactory.getLogger(PersonalizarClienteOnly.class);

    private ClienteCCMapper clienteCCDAO;
    private IParamGSBusiness paramGSBusiness;
    private IAlarmasRABusiness alarmasRABusiness;

    @Override
    public void personalizar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {

        try {
            if (hayDatosUsuarioWeb(cliente)) {

                AlarmasRADTO alarma = setDatosEnvioAlarmaOrNull(cliente);

                if (alarma != null && hayQueGenerarAlarma(cliente)) {

                    generarAlarma(cliente, alarma);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void generarAlarma(ClienteCCDTO cliente, AlarmasRADTO a) throws BusinessException, RuleException, ApiException {
        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
        a.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());

        String locale = setLocaleFromAttributes(cliente);
        ParamGSDTO subject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSAJE_BIENVENIDA_SUBJECT.getKey() + locale);
        ParamGSDTO request = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSAJE_BIENVENIDA_BODY.getKey() + locale);

        if (existeParametro(subject) && existeParametro(request)) {
            a.setTxtSubject(subject.getValor());
            a.setTxtTexto(request.getValor());
            a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|name|", cliente.getTxtNombre()));
            a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|user|", cliente.getTxtUsuarioWeb()));
            a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|passwd|", cliente.getTxtPasswordWeb()));

            a.setCliente(new ClienteCCDTO(cliente.getId()));
            alarmasRABusiness.create(a);
        }
    }

    private AlarmasRADTO setDatosEnvioAlarmaOrNull(ClienteCCDTO cliente) {
        AlarmasRADTO alarma = null;

        if ((!StringUtils.isBlank(cliente.getTxtNumtelf1()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))
                || (!StringUtils.isBlank(cliente.getTxtNumtelf2()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))) {
            alarma = new AlarmasRADTO();
            alarma.setTxtDirmail(Constantes.Alarmas.PREFIJO_SMSTO
                    + (StringUtils.isBlank(cliente.getTxtNumtelf1()) ? cliente.getTxtNumtelf2() : cliente.getTxtNumtelf1()));
        } else {
            if (!StringUtils.isBlank(cliente.getTxtEmail())) {
                alarma = new AlarmasRADTO();
                alarma.setTxtDirmail(Constantes.Alarmas.PREFIJO_MAILTO + cliente.getTxtEmail());
            }
        }
        return alarma;
    }

    private boolean hayQueGenerarAlarma(ClienteCCDTO cliente) {
        boolean generarAlarma = false;

        try {
            Integer count = clienteCCDAO.existe(cliente);
            generarAlarma = count == null || count.intValue() == 0;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return generarAlarma;
    }

    private boolean existeParametro(ParamGSDTO param) {
        return param != null && !StringUtils.isBlank(param.getValor());
    }

    private String setLocaleFromAttributes(ClienteCCDTO cliente) {
        String locale = "";

        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO atr : cliente.getAtributos()) {
                if (atr.getAtributo().getId() == Constantes.Atributos.Cliente.LOCALE) {
                    locale = "_" + StringUtils.trim(atr.getValue());
                }
            }
        }
        return locale;
    }

    private boolean hayDatosUsuarioWeb(ClienteCCDTO cliente) {
        return !StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && !StringUtils.isBlank(cliente.getTxtPasswordWeb());
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }
}
