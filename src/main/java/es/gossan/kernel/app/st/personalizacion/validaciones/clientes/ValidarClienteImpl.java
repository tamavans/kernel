package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.common.utils.validate.ValidateCIFNIF;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.cl.business.IBlackListCLBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    private static Logger logger = LoggerFactory.getLogger(ValidarClienteImpl.class);

    @Qualifier("clienteCCDAO")
    private ClienteCCMapper dao;
    protected IUtilsMessages utilsMessages;
    private IParamGSBusiness paramGSBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IBlackListCLBusiness blackListCLBusiness;

    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto != null) {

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

            // Validación num dias vencimiento
            if (StringUtils.isBlank(dto.getNumDiasvenc())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
            }

            validarFromaPago(dto);
            checkNumDiasVenc(dto);

            generarUsuarioAreaCliente(dto);
            validarUsuarioWeb(dto);
        }

    }

    void generarUsuarioAreaCliente(ClienteCCDTO cliente) {
        if (StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_USUARIO_AREA_CLIENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    if (StringUtils.equals(Constantes.AreaCliente.USUARIO_DNI, param.getValor())) {
                        cliente.setTxtUsuarioWeb(cliente.getTxtIndfiscal());
                    } else {
                        cliente.setTxtUsuarioWeb(String.valueOf(cliente.getCodCliente()));
                    }
                    cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(12));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    void validarFromaPago(ClienteCCDTO cliente) throws RuleException {
        int codNum = 0;
        try {
            codNum = Integer.parseInt(cliente.getNumDiasvenc());
        } catch (Exception ex) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
        }
        if (cliente.getFormapago() != null && cliente.getFormapago().getCodN19() != null && cliente.getFormapago().getCodN19().getValue() > 0
                && codNum <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_NDVENC));
        }
    }

    void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {

        // Validamos el usu web
        if (dto.getTxtUsuarioWeb() != null && !StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            Long valor = null;
            try {
                valor = getDao().buscarWebUserUnico(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
            if (valor != null && valor.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
            }
        }
    }

    private void checkNumDiasVenc(ClienteCCDTO dto) throws RuleException {
        if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null && dto.getNumSerie().getId() > 0) {
            if (!StringUtils.isBlank(dto.getNumDiasvenc())) {
                int i = -1;
                try {
                    i = Integer.parseInt(dto.getNumDiasvenc());
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
                if (i < 1 || i > 366) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NUM_DIAS_VENC_NVALID));
                }
            }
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

        if (forma.getCodN19() != null && forma.getCodN19().getValue() > 0) {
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

            if ((dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIF.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIE.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.PASAPORTE.getValue())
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

    public ClienteCCMapper getDao() {
        return dao;
    }

    public void setDao(ClienteCCMapper dao) {
        this.dao = dao;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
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
}
