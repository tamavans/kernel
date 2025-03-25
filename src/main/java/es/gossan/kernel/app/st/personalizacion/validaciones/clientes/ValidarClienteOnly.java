package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;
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
import es.gossan.kernel.app.st.personalizacion.validaciones.IValidarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteOnly implements IValidarEntidades<ClienteCCDTO> {

    private ClienteCCMapper clienteCCDAO;
    private IUtilsMessages utilsMessages;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        if (cliente != null) {

            String iban = StringUtils.trim(cliente.getTxtNumformatopago());
            if (!StringUtils.isBlank(iban)) {
                // si la entidad es una de estas
                // [13:28:39] Onlycable: Francisco (rebu): 0019
                // [13:28:39] Onlycable: Francisco (rebu): 0217
                // [13:28:41] Onlycable: Francisco (rebu): 0236
                // [13:28:43] Onlycable: Francisco (rebu): 1465

                // --> la forma de pago no puede ser :
                // pago 9,41 ni 50

                String entidad = StringUtils.substring(iban, 4, 8);
                if (cliente.getFormapago() != null && cliente.getFormapago().getId() != null

                        && (cliente.getFormapago().getId().longValue() == 9l || cliente.getFormapago().getId().longValue() == 41l
                                || cliente.getFormapago().getId().longValue() == 50l)

                        && (!StringUtils.startsWith(iban, "ES") || StringUtils.equalsIgnoreCase("0019", entidad)
                                || StringUtils.equalsIgnoreCase("0130", entidad) || StringUtils.equalsIgnoreCase("0217", entidad)
                                || StringUtils.equalsIgnoreCase("0236", entidad) || StringUtils.equalsIgnoreCase("1465", entidad))) {
                    // ---> El IBAN es extragenero utiliza una forma de pago SEPA BASICO
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_IBAN_EXTRANFPGO));
                }
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
                Long valor;
                try {
                    valor = clienteCCDAO.buscarWebUserUnico(cliente);
                } catch (Exception e) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_USU),
                            new Exception(UtilsEnum.instance.toStringObject(cliente), e)); // para q envie el mail.
                }
                if (valor != null && valor.longValue() > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_USU));
                }
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS_OBL));
            }

            if (!StringUtils.isBlank(cliente.getTxtPasswordWeb()) && StringUtils.trim(cliente.getTxtPasswordWeb()).length() < 6) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS));
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                AlarmasRADTO a = null;

                if ((!StringUtils.isBlank(cliente.getTxtNumtelf1()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))
                        || (!StringUtils.isBlank(cliente.getTxtNumtelf2()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))) {
                    a = new AlarmasRADTO();
                    a.setTxtDirmail(Constantes.Alarmas.PREFIJO_SMSTO
                            + (StringUtils.isBlank(cliente.getTxtNumtelf1()) ? cliente.getTxtNumtelf2() : cliente.getTxtNumtelf1()));
                } else {
                    if (!StringUtils.isBlank(cliente.getTxtEmail())) {
                        a = new AlarmasRADTO();
                        a.setTxtDirmail(Constantes.Alarmas.PREFIJO_MAILTO + cliente.getTxtEmail());
                    }
                }

                if (a != null) {

                    boolean generarAlarma = false;

                    try {
                        Integer count = clienteCCDAO.existe(cliente);
                        generarAlarma = count == null || count.intValue() == 0;
                    } catch (Exception ex) {
                        LoggerFactory.getLogger(ValidarClienteOnly.class).error(ex.getMessage(), ex);
                    }

                    if (generarAlarma) {

                        String locale = "";

                        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
                            for (ClienteAtributoCCDTO atr : cliente.getAtributos()) {
                                if (atr.getAtributo().getId() == Constantes.Atributos.Cliente.LOCALE) {
                                    locale = "_" + StringUtils.trim(atr.getValue());
                                }
                            }
                        }

                        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
                        a.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());

                        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_SUBJECT.getKey() + locale);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            a.setTxtSubject(param.getValor());
                            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_BODY.getKey() + locale);
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                a.setTxtTexto(param.getValor());
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|name|", cliente.getTxtNombre()));
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|user|", cliente.getTxtUsuarioWeb()));
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|passwd|", cliente.getTxtPasswordWeb()));
                                if (cliente.getAlarmas() == null)
                                    cliente.setAlarmas(new ArrayList<>());
                                cliente.getAlarmas().add(a);
                            }
                        }
                    }

                }
            }

            cliente.setIndFacturable(1);
        }
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
