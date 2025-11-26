package es.gossan.kernel.app.ge.direccion.business;

import java.text.DecimalFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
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
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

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

        setupData(dto);

        validateData(dto);

        formatCodPostal(dto);

        dto.setTxtNumero(formatTxtNumero(dto.getTxtNumero()));

        dto.setTxtFormatoCalle(generarCalle(dto, utilsMessages));
    }

    @Override
    protected void beforeModify(DireccionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        setupData(dto);

        validateData(dto);

        formatCodPostal(dto);

        dto.setTxtNumero(formatTxtNumero(dto.getTxtNumero()));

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

        if (!StringUtils.isBlank(dto.getTxtNumero()) && !dto.getTxtNumero().replace("0", "").trim().isEmpty()) {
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

    private void validateData(DireccionCCDTO dto) throws ApiException, RuleException, BusinessException {
        if (dto.getTipoDireccion() == null || dto.getTipoDireccion().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "tipoDireccion.id");

        if (dto.getTipoCalle() == null || dto.getTipoCalle().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "tipoCalle.id");

        if (StringUtils.isBlank(dto.getTxtCalle()))
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "txtCalle");

        if (dto.getLocalidad() == null || dto.getLocalidad().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "localidad.id");

        if (StringUtils.isBlank(dto.getCodPostal()))
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0002, "codPostal");

        if (!isValidTxtNumero(dto.getTxtNumero()))
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CC_BUSINESS, GenericErrorEnum.ERROR_0012, "txtNumero");

        // Verificamos que la localidad existe al mismo tiempo que obtenemos los datos de provincia y país.
        dto.setLocalidad(localidadGEBusiness.findById(dto.getLocalidad()));
    }

    /**
     * Valida si el valor del campo {@code txtNumero} cumple con las reglas establecidas.
     * <p>
     * Reglas de validación:
     * <ul>
     * <li>El valor no debe estar vacío.</li>
     * <li>Puede contener guiones medios (-), los cuales se eliminan antes de validar.</li>
     * <li>Debe ser numérico, aunque puede terminar con una letra (ejemplo: "123A").</li>
     * <li>Si no cumple las reglas, devuelve {@code false}; en caso contrario, {@code true}.</li>
     * </ul>
     *
     * @param txtNumero
     *            Cadena que representa el número a validar. Puede ser {@code null}.
     * @return {@code true} si el valor es válido según las reglas; {@code false} en caso contrario.
     */
    public static boolean isValidTxtNumero(@Nullable String txtNumero) {
        // Verifica que el campo txtNumero no esté vacío
        if (!StringUtils.isBlank(txtNumero)) {

            // Elimina los guiones medios del valor
            txtNumero = StringUtils.replace(txtNumero, "-", StringUtils.EMPTY);

            try {
                // Intenta convertir el valor completo a número
                Integer.parseInt(txtNumero);
            } catch (Exception ex) {
                // Si falla, puede ser porque termina con una letra (ej. "123A")

                // Comprueba si el último carácter es una letra (mayúscula o minúscula)
                if (StringUtils.contains("qwertyuiopasdfghjklñzxcvbnmQWERTYUIOPASDFGHJKLÑZXCVBNM", StringUtils.right(txtNumero, 1))) {
                    try {
                        // Intenta convertir la parte numérica (sin la última letra)
                        Integer.parseInt(StringUtils.left(txtNumero, txtNumero.length() - 1));
                    } catch (Exception exs) {
                        // Si también falla, el valor no es válido
                        return false;
                    }
                } else {
                    // Si no termina con letra y no es numérico, el valor no es válido
                    return false;
                }
            }
        }

        // Si pasa todas las validaciones, el valor es válido
        return true;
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
     * Formatea el valor del campo {@code txtNumero} a un formato numérico de tres dígitos.
     * <p>
     * Reglas de funcionamiento:
     * <ul>
     * <li>Si el valor no está vacío ni en blanco, intenta convertirlo a número entero.</li>
     * <li>Si la conversión es exitosa, devuelve el número formateado con tres dígitos (ejemplo: "007", "123").</li>
     * <li>Si ocurre un error en la conversión (por ejemplo, contiene letras), devuelve el valor original sin modificar.</li>
     * <li>Si el valor es nulo o vacío, devuelve el mismo valor (nulo o vacío).</li>
     * </ul>
     *
     * @param txtNumero
     *            Cadena que representa el número a formatear. Puede ser {@code null}.
     * @return El número formateado con tres dígitos si es válido, o el valor original en caso contrario.
     */
    public static String formatTxtNumero(@Nullable String txtNumero) {
        // Verifica que el valor no esté vacío ni en blanco
        if (StringUtils.isNotBlank(txtNumero)) {
            try {
                // Intenta convertir el valor a entero y formatearlo con tres dígitos
                return new DecimalFormat("000").format(Integer.parseInt(txtNumero));
            } catch (Exception ex) {
                // Si ocurre un error (por ejemplo, contiene letras), devuelve el valor original
                return txtNumero;
            }
        }

        // Si el valor es nulo o vacío, devuelve el mismo valor
        return txtNumero;
    }

    private void setupData(DireccionCCDTO dto) {
        dto.setTxtNumero(StringUtils.remove(dto.getTxtNumero(), StringUtils.SPACE));
    }

    public void setCodigoPostalGEBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        this.codigoPostalGEBusiness = codigoPostalGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }
}