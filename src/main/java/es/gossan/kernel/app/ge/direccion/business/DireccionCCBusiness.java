package es.gossan.kernel.app.ge.direccion.business;

import java.text.DecimalFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes.BusinessExceptionCause;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.ge.direccion.mapper.DireccionCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DireccionCCBusiness extends AdapterBasicBusiness<DireccionCCDTO, DireccionCCMapper> implements IDireccionCCBusiness {
    private static final String END_TOKEN_CALLE = ",";
    private static final long serialVersionUID = -8834736851704718989L;

    private ICodigoPostalGEBusiness codigoPostalGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    // Si el código postal no exixte lo damos de alta para tenerlo disponible en un futuro
    private void createCodigoPostal(DireccionCCDTO dto) throws BusinessException, RuleException, ApiException {
        CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

        codigoPostal.setCodPostal(dto.getCodPostal());
        codigoPostal.setLocalidadGEDTO(dto.getLocalidad());

        List<CodigoPostalGEDTO> list = codigoPostalGEBusiness.find(codigoPostal);

        if (list == null || list.isEmpty()) {
            codigoPostalGEBusiness.create(codigoPostal);
        }
    }

    @Override
    protected void beforeCreate(DireccionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validarObligatorios(dto);

        validarOtros(dto);

        formatCodPostal(dto);

        formatTxtNumero(dto);

        dto.setTxtFormatoCalle(generarCalle(dto, utilsMessages));
    }

    @Override
    protected void beforeModify(DireccionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validarObligatorios(dto);

        validarOtros(dto);

        formatCodPostal(dto);

        formatTxtNumero(dto);

        dto.setTxtFormatoCalle(generarCalle(dto, utilsMessages));
    }

    public static String generarCalleConTipoCalle(DireccionCCDTO dto, IUtilsMessages utilsMessages) {
        String result = "";

        if (dto.getTipoCalle() != null && !StringUtils.isBlank(dto.getTipoCalle().getName())) {
            result += dto.getTipoCalle().getName() + " ";
        }

        return result + generarCalle(dto, utilsMessages);
    }

    public static String generarCalle(DireccionCCDTO dto, IUtilsMessages utilsMessages) {
        String result = "";

        if (!StringUtils.isBlank(dto.getTxtCalle())) {
            result += dto.getTxtCalle().trim();
        }

        String numero = generarNumero(dto, utilsMessages);

        return result + (StringUtils.isBlank(numero) ? "" : END_TOKEN_CALLE + numero);
    }

    public static String generarNumero(DireccionCCDTO dto, IUtilsMessages utilsMessages) {
        String result = "";
        String auxToken = "";

        if (!StringUtils.isBlank(dto.getTxtNumero()) && dto.getTxtNumero().replace("0", "").trim().length() > 0) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM);

            if (StringUtils.equalsIgnoreCase(DireccionCCDTO.SNUM, dto.getTxtNumero() != null ? dto.getTxtNumero().trim() : "")) {
                result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + dto.getTxtNumero();
            } else {
                try {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ")
                            + new DecimalFormat("000").format(Integer.parseInt(dto.getTxtNumero().trim()));
                } catch (Exception ex) {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + dto.getTxtNumero().trim();
                }
            }
        }

        if (!StringUtils.isBlank(dto.getTxtLetra())) {
            result += " " + dto.getTxtLetra().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtBloque()) && !StringUtils.equalsIgnoreCase(dto.getTxtBloque(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtBloque().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtEscalera()) && !StringUtils.equalsIgnoreCase(dto.getTxtEscalera(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtEscalera().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtPlanta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPlanta(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS);
            result += " " + dto.getTxtPlanta().trim() + (!StringUtils.isBlank(auxToken) ? auxToken : "");
        }

        if (!StringUtils.isBlank(dto.getTxtPuerta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPuerta(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtPuerta().trim();
        }

        return result;
    }

    @Override
    public DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null || cliente.getTipoDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            return getDao().obtenerDireccionCliente(cliente);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(cliente), ex));
        }
    }

    @Override
    protected void afterCreate(DireccionCCDTO dto, DireccionCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        createCodigoPostal(dto);
    }

    @Override
    protected void afterModify(DireccionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        createCodigoPostal(dto);
    }

    private void validarObligatorios(DireccionCCDTO dto) throws ApiException {
        if (dto.getTipoDireccion() == null || dto.getTipoDireccion().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "tipoDireccion.id"));

        if (dto.getTipoCalle() == null || dto.getTipoCalle().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "tipoCalle.id"));

        if (StringUtils.isBlank(dto.getTxtCalle()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "txtCalle"));

        if (dto.getLocalidad() == null || dto.getLocalidad().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.localidad.id"));

        if (StringUtils.isBlank(dto.getCodPostal()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.codPostal"));
    }

    private void validarOtros(DireccionCCDTO dto) throws RuleException, BusinessException, ApiException {
        // Verificamos que el valor de txtNumero es válido.
        if (StringUtils.isNotBlank(dto.getTxtNumero()) //
                && !StringUtils.isNumeric(dto.getTxtNumero()) //
                && !StringUtils.trim(dto.getTxtNumero()).equals(DireccionCCDTO.SNUM)) {
            throw new ApiException(ClassIdEnum.CLASS_0028, GenericErrorEnum.ERROR_0012, "txtNumero", dto.getTxtNumero());
        }

        // Verificamos que la localidad existe.
        try {
            dto.setLocalidad(localidadGEBusiness.findById(dto.getLocalidad()));
        } catch (RuleException e) {
            if (e.getMessage().equals(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO))) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NOT_EXISTS));
            } else {
                throw e;
            }
        }
    }

    /**
     * Formatea el codPostal en un objeto DireccionCCDTO para que tenga exactamente 5 dígitos. <br>
     * <br>
     * Si el código postal no está en blanco, se eliminan los espacios en blanco al principio y al final, y se completa con ceros a la izquierda hasta
     * que tenga 5 dígitos.
     *
     * @param dto
     *            El objeto DireccionCCDTO que contiene el codPostal a formatear.
     */
    private void formatCodPostal(DireccionCCDTO dto) {
        if (StringUtils.isNotBlank(dto.getCodPostal())) {
            dto.setCodPostal(StringUtils.trim(dto.getCodPostal()));
            for (int i = dto.getCodPostal().length(); i < 5; i++) {
                dto.setCodPostal("0" + dto.getCodPostal());
            }
        }
    }

    /**
     * Formatea el txtNumero en un objeto DireccionCCDTO para que tenga exactamente 3 dígitos. <br>
     * <br>
     * Si la cadena no está en blanco y es un número, se convierte a entero y se completa con ceros a la izquierda hasta que tenga 3 dígitos.<br>
     * Si el número es 0, se establece a null.<br>
     * Si la cadena no es un número, se eliminan los espacios en blanco al principio y al final.
     *
     * @param dto
     *            El objeto DireccionCCDTO que contiene el txtNumero a formatear.
     */
    private void formatTxtNumero(DireccionCCDTO dto) {
        if (StringUtils.isNotBlank(dto.getTxtNumero())) {
            // Verifica si la longitud de la cadena es menor que 3
            if (StringUtils.isNumeric(dto.getTxtNumero())) {
                int numero = (int) Float.parseFloat(dto.getTxtNumero().replace(",", "."));

                if (numero == 0) {
                    dto.setTxtNumero(null);
                } else {
                    // Si es menor que 3, completa con ceros a la izquierda hasta que tenga 3 dígitos
                    if (dto.getTxtNumero().length() < 3) {
                        dto.setTxtNumero(String.format("%03d", numero));
                    }
                }
            } else {
                dto.setTxtNumero(StringUtils.trim(dto.getTxtNumero()));
            }
        }
    }

    public void setCodigoPostalGEBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        this.codigoPostalGEBusiness = codigoPostalGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }
}