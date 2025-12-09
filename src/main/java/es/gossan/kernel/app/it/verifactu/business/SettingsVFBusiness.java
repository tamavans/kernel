package es.gossan.kernel.app.it.verifactu.business;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.helpers.cert.CertUtils;
import es.gossan.helpers.core.utils.CacheUtil;
import es.gossan.helpers.encryption.SecureEncryptionUtils;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.IObfuscatedFileService;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SettingsVFBusiness implements ISettingsVFBusiness {

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * {@link FinalKeyPropertiesEnum#ES_GOSSAN_CORE_GENERIC_MESSAGES_REQUIRED_PASS_MINUSCULA_MAYUSCULA_DIGITO_CARACTER_ESPECIAL_DIGITOS}
         */
        ERROR_1001("1001", FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_MESSAGES_REQUIRED_PASS_MINUSCULA_MAYUSCULA_DIGITO_CARACTER_ESPECIAL_DIGITOS), //
        /**
         * {@link FinalKeyPropertiesEnum#ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_VALIDATE_CERTIFICADO_NO_VALIDO}
         */
        ERROR_1002("1002", FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_VALIDATE_CERTIFICADO_NO_VALIDO), //
        /**
         * {@link FinalKeyPropertiesEnum#ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_VALIDATE_CERTIFICADO_O_CONTRASENIA_NO_VALIDOS}
         */
        ERROR_1003("1003", FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_VALIDATE_CERTIFICADO_O_CONTRASENIA_NO_VALIDOS), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

    }

    private static final String PARAM_ENTORNO_PRUEBAS = "VERIFACTU_ENTORNO_PRUEBAS";
    private static final String PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES = "VERIFACTU_URL_VALIDAR_FACTURAS_VERIFICABLES";
    private static final String PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST = "VERIFACTU_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST";
    private static final String PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES = "VERIFACTU_URL_VALIDAR_FACTURAS_NO_VERIFICABLES";
    private static final String PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST = "VERIFACTU_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST";
    private static final String PARAM_CERTIFICADO_NOMBRE = "VERIFACTU_CERTIFICADO_NOMBRE";
    private static final String PARAM_CERTIFICADO_PASS = "VERIFACTU_CERTIFICADO_PASS";
    private static final String PARAM_NUMERO_INSTALACION = "VERIFACTU_NUMERO_INSTALACION";
    private static final String PARAM_PINTAR_QR = "VERIFACTU_PINTAR_QR";
    private static final String PARAM_MAIL_NOTIFICACION_EXCEPCIONES = "VERIFACTU_MAIL_NOTIFICACION_EXCEPCIONES";
    private static final String PARAM_FECHA_INICIO = "VERIFACTU_FECHA_INICIO";

    private static final String MAIL_NOTIFICACION_EXCEPCIONES = "mmmadrid@gossan.es, manuel@gossan.es, soporte@gossan.es";
    private static final int MIN_PASS_LENGTH = 15;

    private final IParamGSBusiness paramGSBusiness;
    private final IObfuscatedFileService obfuscatedFileService;
    private final IContextApp contextApp;

    @Autowired
    public SettingsVFBusiness( //
            IParamGSBusiness paramGSBusiness, //
            IObfuscatedFileService obfuscatedFileService, //
            IContextApp contextApp //
    ) {
        this.paramGSBusiness = paramGSBusiness;
        this.obfuscatedFileService = obfuscatedFileService;
        this.contextApp = contextApp;
    }

    @Override
    public void persistir(SettingVFDTO dto, byte[] certificado) throws RuleException, BusinessException, ApiException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0001);

            initialize(dto, certificado);

            verify(dto, certificado);

            paramGSBusiness.persistirValor(PARAM_ENTORNO_PRUEBAS, dto.isEntornoPruebas() ? "1" : "0");
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES, dto.getUrlValidarFacturasVerificables());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST, dto.getUrlValidarFacturasVerificablesTest());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES, dto.getUrlValidarFacturasNoVerificables());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST, dto.getUrlValidarFacturasNoVerificablesTest());
            paramGSBusiness.persistirValor(PARAM_CERTIFICADO_NOMBRE, dto.getCertificadoNombre());
            paramGSBusiness.persistirValor(PARAM_CERTIFICADO_PASS,
                    SecureEncryptionUtils.encrypt(dto.getCertificadoPass(), Constantes.Security.PASS_ENCRYPTION_KEY));
            paramGSBusiness.persistirValor(PARAM_NUMERO_INSTALACION, dto.getNumeroInstalacion());
            paramGSBusiness.persistirValor(PARAM_PINTAR_QR, dto.isPintarQR() ? "1" : "0");
            paramGSBusiness.persistirValor(PARAM_MAIL_NOTIFICACION_EXCEPCIONES, dto.getMailNotificacionExcepciones());
            paramGSBusiness.persistirValor(PARAM_FECHA_INICIO, new SimpleDateFormat(Constantes.DateFormat.ISO_DATE).format(dto.getFechaInicio()));

            if (certificado != null)
                obfuscatedFileService.save(SettingsVFBusiness.class.getSimpleName() + PARAM_CERTIFICADO_NOMBRE,
                        new ByteArrayInputStream(certificado));

            persistirToCache(dto);
        } catch (GeneralSecurityException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public SettingVFDTO recuperar() throws RuleException, BusinessException, ApiException {
        try {
            SettingVFDTO setting = recuperarFromCache();

            if (setting == null) {
                setting = new SettingVFDTO();

                String valor = paramGSBusiness.obtenerValor(PARAM_ENTORNO_PRUEBAS);

                if (StringUtils.isNumeric(valor))
                    setting.setEntornoPruebas(Double.parseDouble(valor) != 0);
                else
                    setting.setEntornoPruebas(true);

                setting.setUrlValidarFacturasVerificables(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES));
                setting.setUrlValidarFacturasVerificablesTest(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST));
                setting.setUrlValidarFacturasNoVerificables(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES));
                setting.setUrlValidarFacturasNoVerificablesTest(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST));
                setting.setCertificadoNombre(paramGSBusiness.obtenerValor(PARAM_CERTIFICADO_NOMBRE));
                setting.setCertificadoPass(obtenerCertificadoPass());
                setting.setNumeroInstalacion(paramGSBusiness.obtenerValor(PARAM_NUMERO_INSTALACION));

                valor = paramGSBusiness.obtenerValor(PARAM_PINTAR_QR);

                if (StringUtils.isNumeric(valor))
                    setting.setPintarQR(Double.parseDouble(valor) != 0);
                else
                    setting.setPintarQR(false);

                setting.setMailNotificacionExcepciones(paramGSBusiness.obtenerValor(PARAM_MAIL_NOTIFICACION_EXCEPCIONES));

                valor = paramGSBusiness.obtenerValor(PARAM_FECHA_INICIO);

                if (StringUtils.isBlank(valor)) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.set(2027, 0, 1, 0, 0, 0); // Por defecto el 01/01/2027
                    setting.setFechaInicio(calendar.getTime());
                } else {
                    setting.setFechaInicio(new SimpleDateFormat(Constantes.DateFormat.ISO_DATE).parse(valor));
                }

                persistirToCache(setting);
            }

            return setting;
        } catch (GeneralSecurityException | ParseException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void verify(SettingVFDTO dto, byte[] certificado) throws RuleException, BusinessException {
        try {
            if (StringUtils.isBlank(dto.getUrlValidarFacturasVerificables()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_VERIFICABLES);

            if (StringUtils.isBlank(dto.getUrlValidarFacturasVerificablesTest()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST);

            if (StringUtils.isBlank(dto.getUrlValidarFacturasNoVerificables()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_NO_VERIFICABLES);

            if (StringUtils.isBlank(dto.getUrlValidarFacturasNoVerificablesTest()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST);

            if (StringUtils.isBlank(dto.getNumeroInstalacion()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_NUMERO_INSTALACION);

            if (dto.getNumeroInstalacion().length() > SettingVFDTO.NUMERO_INSTALACION_SIZE)
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0007,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_NUMERO_INSTALACION,
                        dto.getNumeroInstalacion().length(), SettingVFDTO.NUMERO_INSTALACION_SIZE);

            if (StringUtils.isBlank(dto.getMailNotificacionExcepciones()))
                dto.setMailNotificacionExcepciones(MAIL_NOTIFICACION_EXCEPCIONES);

            if (StringUtils.isBlank(dto.getCertificadoNombre()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_CERTIFICADO_NOMBRE);

            if (StringUtils.isBlank(dto.getCertificadoPass()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_CERTIFICADO_PASS);

            if (!UtilsEnum.instance.validPassword(dto.getCertificadoPass(), true, true, true, true, MIN_PASS_LENGTH))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, ClassErrorEnum.ERROR_1001,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_PASS, MIN_PASS_LENGTH);

            if (certificado != null && !CertUtils.validatePKCS12(certificado, dto.getCertificadoPass()))
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, ClassErrorEnum.ERROR_1002);

            if (dto.getFechaInicio() == null)
                throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_FECHAINICIO);

        } catch (KeyStoreException | NoSuchAlgorithmException | CertificateException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (IOException e) {
            throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, ClassErrorEnum.ERROR_1003);
        }
    }

    @Override
    public Path getCertificadoRuta(SettingVFDTO dto) throws BusinessException {
        return obfuscatedFileService.getPath(SettingsVFBusiness.class.getSimpleName() + PARAM_CERTIFICADO_NOMBRE);
    }

    private void initialize(SettingVFDTO dto, byte[] certificado) throws BusinessException, GeneralSecurityException {
        if (certificado == null) {
            dto.setCertificadoNombre(paramGSBusiness.obtenerValor(PARAM_CERTIFICADO_NOMBRE));
            dto.setCertificadoPass(obtenerCertificadoPass());
        }
    }

    @Nullable
    private String obtenerCertificadoPass() throws BusinessException, GeneralSecurityException {
        String pass = paramGSBusiness.obtenerValor(PARAM_CERTIFICADO_PASS);

        if (StringUtils.isNotBlank(pass))
            return SecureEncryptionUtils.decrypt(pass, Constantes.Security.PASS_ENCRYPTION_KEY);
        else
            return null;
    }

    private SettingVFDTO recuperarFromCache() {
        return CacheUtil.service.getResource(//
                contextApp.getUser().getConnectionProfile().name(), //
                getClass().getName(), //
                "SettingVFDTO", //
                SettingVFDTO.class);
    }

    private void persistirToCache(SettingVFDTO dto) {
        CacheUtil.service.addResource( //
                contextApp.getUser().getConnectionProfile().name(), //
                getClass().getName(), //
                "SettingVFDTO", //
                dto, //
                CacheUtil.MAX_TIME_ALIVE_NO_EXPIRATION);
    }

}