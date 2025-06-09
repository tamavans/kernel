package es.gossan.kernel.app.cc.clientes.business;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.common.utils.validate.ValidateCIFNIF;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.cl.business.IBlackListCLBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.it.intranet.business.IUserIntranetBusiness;
import es.gossan.kernel.app.st.personalizacion.validaciones.ContextoValidacion;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class ValidarClienteCCBusiness implements IValidarClienteCCBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ValidarClienteCCBusiness.class);

    private ClienteCCMapper clienteCCDAO;
    private IUtilsMessages utilsMessages;
    private IContextApp contextApp;
    private GosSecurity gosSecurity;
    private IParamGSBusiness paramGSBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IBlackListCLBusiness blackListCLBusiness;
    private ContextoValidacion contextoValidacion;
    private IUserIntranetBusiness userIntranetBusiness;

    @Override
    public void checkForNew(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (Boolean.TRUE.equals(dto.getModoCodigoCliente())) {
            if (dto.getId() == null || dto.getId().longValue() < 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_OBLIGATORIO));
            } else {
                Integer count = null;
                try {
                    count = clienteCCDAO.existe(new ClienteCCDTO(dto.getId()));
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                }
                if (count != null && count.intValue() > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_YA_EXISTE));
                }
            }
        }

        if (dto.getDomain() != null && !gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
            GosUserDTO user = contextApp.getUser();
            boolean encontrado = false;
            for (DomainDTO d : user.getDominios()) {
                if (d.getId().equals(dto.getDomain())) {
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_DOMINIO_OBLIGATORIO));
            }
        }

        checkCliente(dto);

        userIntranetBusiness.checkForNew(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    @Override
    public void checkForUpdate(ClienteCCDTO dto, ClienteCCDTO entityOriginal) throws RuleException, BusinessException, ApiException {
        if (entityOriginal == null) {
            throw new RuleException("El cliente no existe");
        }

        if (!UtilsEnum.instance.equalsObject(entityOriginal.getDomain(), dto.getDomain())
                && !gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (!UtilsEnum.instance.equalsObject(entityOriginal.getIndFacturable(), dto.getIndFacturable())
                && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE_FACTURABLE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (entityOriginal.getCodPassToken() == null || entityOriginal.getCodPassToken().equals(dto.getCodPassToken())) {
            dto.setCodPassTokenSave(System.currentTimeMillis());
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD));
        }

        checkCliente(dto);

        userIntranetBusiness.checkForUpdate(new UserIntranetDTO(entityOriginal.getTxtUsuarioWeb()), new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    protected void checkCliente(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_NOMBRE));
        }

        checkFiscalId(dto);

        checkNacionalidad(dto);

        if (dto.getCatCliente() == null || dto.getCatCliente().getId() == null || dto.getCatCliente().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATCLIENTE));
        }

        if (dto.getCatImpositiva() == null || dto.getCatImpositiva().getId() == null || dto.getCatImpositiva().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATIMPOSITIVA));
        }

        if (dto.getTipoImpresion() == null || dto.getTipoImpresion().getId() == null || dto.getTipoImpresion().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_TIPOIMPRESO));
        }

        if (dto.getGrpImpresion() == null || dto.getGrpImpresion().getId() == null || dto.getGrpImpresion().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_GRUPOIMPRESION, "Grupo Llamadas"));
        }

        if (dto.getCiclo() == null || dto.getCiclo().getId() == null || dto.getCiclo().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CICLO));
        }

        if (!StringUtils.isBlank(dto.getTxtEmail()) && !EmailValidator.instance.validarMail(dto.getTxtEmail())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_EMAIL_NVALID));
        }

        checkAddress(dto);

        checkPayMethod(dto);

        List<BlackListCLDTO> blackList = blackListCLBusiness.find(new BlackListCLDTO(dto.getTxtIndfiscal()));
        if (blackList != null && !blackList.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_BLACK_LIST));
        }

        checkNumDiasVenc(dto);

        validarUsuarioWeb(dto);

        contextoValidacion.obtenerValidadorCliente().validar(dto);
    }

    private void checkNumDiasVenc(ClienteCCDTO dto) throws RuleException {
        int i = -1;

        try {
            i = Integer.parseInt(dto.getNumDiasvenc());
        } catch (Exception ex) {
            // NumDiasven debe de ser numérico
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
        }

        // El número de dias de vencimiento debe de estar entre 1 y 366, ambos incluidos
        if (i < 1 || i > 366) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NUM_DIAS_VENC_NVALID));
        }
    }

    private void checkPayMethod(ClienteCCDTO dto) throws RuleException {
        if (dto.getFormapago() == null || dto.getFormapago().getId() == null || dto.getFormapago().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO));
        }

        FormaPagoCODTO forma = null;
        try {
            forma = formasPagoCOBusiness.findById(dto.getFormapago());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        if (forma == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO));
        }

        if (forma.getCodN19() != null && forma.getCodN19() != FormaPagoCOCodN19Enum.NO_ES_N19) {
            if (StringUtils.isBlank(dto.getTxtNumformatopago())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO));
            } else if (!IbanUtil.isValid(dto.getTxtNumformatopago())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID));
            }
        }
    }

    private void checkAddress(ClienteCCDTO dto) throws RuleException {
        Set<Long> uniqueAddress = new TreeSet<>();

        if (dto.getDirecciones() == null || dto.getDirecciones().isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT));
        } else {
            boolean encontradoFacturacion = false;
            boolean encontradoInstalacion = false;

            for (DireccionClienteCCDTO dir : dto.getDirecciones()) {
                checkRerquiredAddressField(dir);

                if (!encontradoFacturacion && TipoDireccionEnum.FACTURACION.getValue() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                    encontradoFacturacion = true;
                }
                if (!encontradoInstalacion && TipoDireccionEnum.INSTALACION.getValue() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                    encontradoInstalacion = true;
                }

                if (uniqueAddress.contains(dir.getDireccion().getTipoDireccion().getId())) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_REPEAT));
                } else {
                    uniqueAddress.add(dir.getDireccion().getTipoDireccion().getId());
                }
            }

            if (!encontradoFacturacion) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT));
            }

            if (!encontradoInstalacion) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_INST));
            }
        }

    }

    private void checkRerquiredAddressField(DireccionClienteCCDTO dir) throws RuleException {
        if (dir.getDireccion() == null || dir.getDireccion().getTipoDireccion() == null || dir.getDireccion().getTipoDireccion().getId() == null
                || dir.getDireccion().getTipoDireccion().getId().longValue() <= 0 || dir.getDireccion().getLocalidad() == null
                || dir.getDireccion().getLocalidad().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR));
        }
    }

    private void checkFiscalId(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CIFNIF));
        }

        if (dto.getTipoIdentificador() == null || dto.getTipoIdentificador().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CIFNIF));
        }

        String deshabilitarValidacionFiscal = paramGSBusiness.obtenerValor(FinalParamGSEnum.BE_DESHABILITAR_VALIDACION_FISCAL);
        if (StringUtils.isBlank(deshabilitarValidacionFiscal)) {
            switch (TipoIdentificacionEnum.fromValue(dto.getTipoIdentificador().getId().longValue())) {
                case NIF:
                    if (!ValidateCIFNIF.instance.validateNIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case DNI:
                    if (!ValidateCIFNIF.instance.validateNIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DNI_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case CIF:
                    if (!ValidateCIFNIF.instance.validateCIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CIF_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case NIE:
                    if (!ValidateCIFNIF.instance.validateNIE(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIE_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() == Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL));
                    }
                    break;
                case PASAPORTE:
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() == Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL));
                    }
                    break;
                default:
                    // Nada que hacer
                    //
            }

            if ((dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.DNI.getValue())
                    || dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue())
                    || dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.NIF.getValue())
                    || dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.NIE.getValue())
                    || dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.PASAPORTE.getValue()))
                    && StringUtils.isBlank(dto.getTxtApellido())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PRIMER_APELL_OBL));
            }
        }
    }

    private void checkNacionalidad(ClienteCCDTO dto) throws RuleException {
        if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId().intValue() == 340) { // ESPAÑA
            if (TipoIdentificacionEnum.CIF.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.DNI.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.NIF.getValue() != dto.getTipoIdentificador().getId().longValue()) {
                // El identificador fiscal no es correcto para la nacionalidad seleccionada
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
            }
        } else {// extranjero
            if (TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
                // El identificador fiscal no es correcto para la nacionalidad seleccionada
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
            }
        }
    }

    private void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto.getTxtUsuarioWeb() != null && !StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            Long valor = null;
            try {
                valor = clienteCCDAO.buscarWebUserUnico(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
            if (valor != null && valor.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
            }
        }
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }

    public void setContextoValidacion(ContextoValidacion contextoValidacion) {
        this.contextoValidacion = contextoValidacion;
    }

    public void setUserIntranetBusiness(IUserIntranetBusiness userIntranetBusiness) {
        this.userIntranetBusiness = userIntranetBusiness;
    }

}
