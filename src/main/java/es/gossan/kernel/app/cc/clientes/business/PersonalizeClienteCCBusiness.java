package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoHerenciaClienteEnum;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.ra.alarmas.TiposAlarmasEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.cc.clientes.IClienteCCDTOConverter;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.app.st.personalizacion.acciones.ContextoAccionesNuevasEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class PersonalizeClienteCCBusiness implements IPersonalizeClienteCCBusiness {

    private static final Logger logger = LoggerFactory.getLogger(PersonalizeClienteCCBusiness.class);

    protected IUtilsMessages utilsMessages;

    private ClienteCCMapper clienteCCDAO;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IClienteCCDTOConverter clienteCCDTOConverter;
    private ContextoAccionesNuevasEntidades contextoAccionesNuevasEntidades;
    private IParamGSBusiness paramGSBusiness;
    private IAlarmasRABusiness alarmasRABusiness;

    public static final long ATRIBUTO_CLIENTE_POTENCIAL = 8000001l;
    public static final long ATRIBUTO_LOCALE_CLIENTE = 8000005l;

    @Override
    public void personalizeForNew(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
                item.setCliente(dto);
                direccionClienteCCBusiness.create(item);
            }
        }

        if (dto.getCodClienteP() != null) {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(dto.getCodClienteP());
            cliente.setCodTipcliente(TipoHerenciaClienteEnum.CON_HIJOS.getValue());
            try {
                clienteCCDAO.updateSubnivel(cliente);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }

        createBICliente(dto);

        ParamGSDTO enviarMensajeBienvenida = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ENVIAR_MENSAJE_BIENVENIDA.getKey());

        if (existeParametro(enviarMensajeBienvenida) && enviarMensajeBienvenida.getValor().equals("1")) {
            enviarMensajeBienvenida(dto);
        }

        contextoAccionesNuevasEntidades.obtenerPersonalizadorCliente().personalizar(dto); // Aquí el envío de only
    }

    private void createBICliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        ClientesBIDTO bicliente = clienteCCDTOConverter.toBIDTO(dto);
        try {
            List<PeriodosBIDTO> list = null;
            list = clienteCCDAO.obtenerPeriodoCliente(dto);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }

            clientesBIBusiness.create(bicliente);

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(Calendar.MONTH, +1);

            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setCodCliente(dto.getCodCliente());
            filtro.setFecDesde(gc.getTime());
            filtro.setFecHasta(null);

            filtro.setCiclo(new CiclosBIDTO(dto.getCiclo().getId()));

            list = clienteCCDAO.obtenerPeriodoCliente(filtro);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }
            clientesBIBusiness.create(bicliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void enviarMensajeBienvenida(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {

        try {
            if (!esClientePotencial(cliente)) {
                ParamGSDTO subject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MENSAJE_BIENVENIDA_SUBJECT.getKey());
                ParamGSDTO template = paramGSBusiness
                        .obtenerParametro(FinalParamGSEnum.MENSAJE_BIENVENIDA_TEMPLATE.getKey() + setLocaleFromAttributes(cliente));

                if (existeParametro(subject) //
                        && existeParametro(template) //
                        && hayDatosUsuarioWeb(cliente) //
                        && hayQueGenerarAlarma(cliente)) {

                    generarAlarma(cliente, subject, template);

                }
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void generarAlarma(ClienteCCDTO cliente, ParamGSDTO subject, ParamGSDTO template) throws BusinessException {
        AlarmasRADTO a = new AlarmasRADTO();
        a.setTxtDirmail(Constantes.Alarmas.PREFIJO_MAILTO + cliente.getTxtEmail());
        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
        a.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());
        a.setTxtSubject(subject.getValor());

        try {
            ObjectMapper omapper = new ObjectMapper();
            Map<String, String> map = new HashMap<>();
            map.put("template", template.getValor());
            map.put("user", cliente.getTxtUsuarioWeb());
            map.put("passwd", cliente.getTxtPasswordWeb());
            map.put("name", cliente.getTxtNombre());

            a.setTxtTexto(omapper.writeValueAsString(map));
            a.setCliente(new ClienteCCDTO(cliente.getId()));

            alarmasRABusiness.create(a);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private boolean existeParametro(ParamGSDTO param) {
        return param != null && !StringUtils.isBlank(param.getValor());
    }

    private boolean hayDatosUsuarioWeb(ClienteCCDTO cliente) {
        return !StringUtils.isBlank(cliente.getTxtEmail()) //
                && !StringUtils.isBlank(cliente.getTxtUsuarioWeb()) //
                && !StringUtils.isBlank(cliente.getTxtPasswordWeb());
    }

    private boolean hayQueGenerarAlarma(ClienteCCDTO cliente) {
        try {
            Integer count = clienteCCDAO.existe(cliente);
            return count == null || count.intValue() == 0;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return false;
    }

    private String setLocaleFromAttributes(ClienteCCDTO cliente) {
        String locale = "";

        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO atr : cliente.getAtributos()) {
                if (atr.getAtributo().getId() == ATRIBUTO_LOCALE_CLIENTE) {
                    locale = "_" + StringUtils.trim(atr.getValue());
                }
            }
        }
        return locale;
    }

    private boolean esClientePotencial(ClienteCCDTO cliente) {
        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO at : cliente.getAtributos()) {
                if (at.getAtributo() != null //
                        && at.getAtributo().getId() != null //
                        && at.getAtributo().getId().longValue() == ATRIBUTO_CLIENTE_POTENCIAL //
                        && ("SI".equalsIgnoreCase(at.getValue()) || //
                                "SÍ".equalsIgnoreCase(at.getValue()) || //
                                "YES".equalsIgnoreCase(at.getValue())) //
                ) {
                    return true;
                }
            }
        }
        return false;
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setClienteCCDTOConverter(IClienteCCDTOConverter clienteCCDTOConverter) {
        this.clienteCCDTOConverter = clienteCCDTOConverter;
    }

    public void setContextoAccionesNuevasEntidades(ContextoAccionesNuevasEntidades contextoAccionesNuevasEntidades) {
        this.contextoAccionesNuevasEntidades = contextoAccionesNuevasEntidades;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }
}
