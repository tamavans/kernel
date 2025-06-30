package es.gossan.kernel.app.cc.clientes.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoHerenciaClienteEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.ge.direccion.business.ITipoCalleCCBusiness;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.ContextoAsignarValores;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class ConfigureClienteCCBusiness implements IConfigureClienteCCBusiness {

    private IContextApp contextApp;
    private ClienteCCMapper clienteCCDAO;
    private IParamGSBusiness paramGSBusiness;
    private ContextoAsignarValores contextoAsignarValores;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;

    @Override
    public void setUpForNew(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getId() == null || dto.getModoCodigoCliente() == null || Boolean.FALSE.equals(dto.getModoCodigoCliente())) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CC_CLIENTE_SECUENCE);

            if (param == null || StringUtils.isBlank(param.getValor())) {
                try {
                    dto.setId(clienteCCDAO.nextId());
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            } else {
                try {
                    dto.setId(clienteCCDAO.secuenceId());
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }
        }

        dto.setCodSec(1l);
        dto.setCodTipcliente(0l);
        dto.setFecAlta(new Date());
        dto.setFecDesde(new Date());
        dto.setIndActuacion(0);
        dto.setIndAlta(0);

        if (dto.getIndFacturable() == null || dto.getIndFacturable().intValue() != 0) {
            dto.setIndFacturable(1);
        }

        if (dto.getCodTipcliente() == null || dto.getCodTipcliente().equals(TipoHerenciaClienteEnum.CON_HIJOS.getValue())) {
            dto.setCodTipcliente(TipoHerenciaClienteEnum.SIN_HIJOS.getValue());
        }

        if (dto.getDomain() == null) {
            GosUserDTO user = contextApp.getUser();
            if (user.getDominios() != null && !user.getDominios().isEmpty()) {
                dto.setDomain(user.getDominios().get(0).getId());
                for (DomainDTO d : user.getDominios()) {
                    if (d.getDf() != null && d.getDf().intValue() == 1) {
                        dto.setDomain(d.getId());
                        break;
                    }
                }
            } else {
                dto.setDomain(null);
            }
        }

        if (StringUtils.isBlank(dto.getNumDiasvenc())) {
            dto.setNumDiasvenc("1");
        }

        setUpCommon(dto);
    }

    private void setUpCommon(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        dto.setTxtEmail(StringUtils.lowerCase(StringUtils.trim(dto.getTxtEmail())));
        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        dto.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        dto.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));
        dto.setCodPassTokenSave(System.currentTimeMillis());

        if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null) {
            dto.setNacionalidad(new PaisGEDTO(Constantes.Direcciones.PAIS_ESP));
        }

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() != FormaPagoCOCodN19Enum.NO_ES_N19
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
            }
        }

        dto.setNumDiasvenc(establecerNumDiasVencimiento(dto));

        dto.getDireccion().setTipoCalle(tipoCalleCCBusiness.findById(dto.getDireccion().getTipoCalle()));

        setupIntranet(dto);

        contextoAsignarValores.obtenerAsignadorValoresCliente().asignarValores(dto);
    }

    @Override
    public void setUpForUpdate(ClienteCCDTO dto, ClienteCCDTO entityOriginal) throws BusinessException, RuleException, ApiException {
        setUpCommon(dto);

        if (dto.getCodTipcliente() == null || dto.getCodTipcliente().longValue() < 0)
            dto.setCodTipcliente(entityOriginal.getCodTipcliente());

        // Chema indica que no se permite editar el ciclo de un cliente, para modificarlo tienen que solicitarlo a soporte.
        dto.setCiclo(entityOriginal.getCiclo());
    }

    private void setupIntranet(ClienteCCDTO dto) throws BusinessException {
        if (StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_USUARIO_AREA_CLIENTE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                if (StringUtils.equals(Constantes.AreaCliente.USUARIO_DNI, param.getValor())) {
                    dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
                } else {
                    dto.setTxtUsuarioWeb(String.valueOf(dto.getCodCliente()));
                }
                dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(12));
            }
        }
    }

    private String establecerNumDiasVencimiento(ClienteCCDTO dto) throws BusinessException {
        Long vNumDiasVenc;
        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NUM_DIASVENC_LIBRE) != null) {
            try {
                vNumDiasVenc = Long.parseLong(dto.getNumDiasvenc());
            } catch (java.lang.NumberFormatException e) {
                vNumDiasVenc = 1l;
            }

            if (vNumDiasVenc < 0) {
                vNumDiasVenc = -1l;
            } else if (vNumDiasVenc == 0) {
                vNumDiasVenc = 1l;
            }
        } else {
            if (StringUtils.equalsIgnoreCase(dto.getNumDiasvenc(), "-1")) {
                vNumDiasVenc = -1L;
            } else {
                vNumDiasVenc = 1l;
            }
        }
        return vNumDiasVenc.toString();
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setContextoAsignarValores(ContextoAsignarValores contextoAsignarValores) {
        this.contextoAsignarValores = contextoAsignarValores;
    }

    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }
}
