package es.gossan.kernel.app.it.verifactu.business;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.encryption.ReversibleEncryption;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SettingsVFBusiness implements ISettingsVFBusiness {

    private static final String PARAM_ENTORNO_PRUEBAS = "VERIFACTU_ENTORNO_PRUEBAS";
    private static final String PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES = "VERIFACTU_URL_VALIDAR_FACTURAS_VERIFICABLES";
    private static final String PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST = "VERIFACTU_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST";
    private static final String PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES = "VERIFACTU_URL_VALIDAR_FACTURAS_NO_VERIFICABLES";
    private static final String PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST = "VERIFACTU_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST";
    private static final String PARAM_CERTIFICADO_RUTA = "VERIFACTU_CERTIFICADO_RUTA";
    private static final String PARAM_CERTIFICADO_PASS = "VERIFACTU_CERTIFICADO_PASS";
    private static final String PARAM_NUMERO_INSTALACION = "VERIFACTU_NUMERO_INSTALACION";
    private static final String PARAM_PINTAR_QR = "VERIFACTU_PINTAR_QR";
    private static final String PARAM_MAIL_NOTIFICACION_EXCEPCIONES = "VERIFACTU_MAIL_NOTIFICACION_EXCEPCIONES";

    private static final String MAIL_NOTIFICACION_EXCEPCIONES = "mmmadrid@gossan.es, manuel@gossan.es, soporte@gossan.es";
    private final IParamGSBusiness paramGSBusiness;

    @Autowired
    public SettingsVFBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    @Override
    public void persistir(SettingVFDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            verify(dto);

            paramGSBusiness.persistirValor(PARAM_ENTORNO_PRUEBAS, dto.isEntornoPruebas() ? "1" : "0");
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES, dto.getUrlValidarFacturasVerificables());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST, dto.getUrlValidarFacturasVerificablesTest());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES, dto.getUrlValidarFacturasNoVerificables());
            paramGSBusiness.persistirValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST, dto.getUrlValidarFacturasNoVerificablesTest());
            paramGSBusiness.persistirValor(PARAM_CERTIFICADO_RUTA, dto.getCertificadoRuta());
            paramGSBusiness.persistirValor(PARAM_CERTIFICADO_PASS,
                    ReversibleEncryption.encrypt(dto.getCertificadoPass(), Constantes.Verifactu.CETIFICADO_PASS_ENCRYPTION_KEY));
            paramGSBusiness.persistirValor(PARAM_NUMERO_INSTALACION, dto.getNumeroInstalacion());
            paramGSBusiness.persistirValor(PARAM_PINTAR_QR, dto.isPintarQR() ? "1" : "0");
            paramGSBusiness.persistirValor(PARAM_MAIL_NOTIFICACION_EXCEPCIONES, dto.getMailNotificacionExcepciones());
        } catch (InvalidKeyException | NoSuchAlgorithmException | IllegalBlockSizeException | BadPaddingException | InvalidAlgorithmParameterException
                | NoSuchPaddingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public SettingVFDTO recuperar() throws RuleException, BusinessException, ApiException {
        try {
            SettingVFDTO setting = new SettingVFDTO();

            String valor = paramGSBusiness.obtenerValor(PARAM_ENTORNO_PRUEBAS);

            if (StringUtils.isNumeric(valor))
                setting.setEntornoPruebas(Double.parseDouble(valor) != 0);
            else
                setting.setEntornoPruebas(true);

            setting.setUrlValidarFacturasVerificables(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES));
            setting.setUrlValidarFacturasVerificablesTest(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST));
            setting.setUrlValidarFacturasNoVerificables(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES));
            setting.setUrlValidarFacturasNoVerificablesTest(paramGSBusiness.obtenerValor(PARAM_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST));
            setting.setCertificadoRuta(paramGSBusiness.obtenerValor(PARAM_CERTIFICADO_RUTA));

            setting.setCertificadoPass(paramGSBusiness.obtenerValor(PARAM_CERTIFICADO_PASS));

            if (StringUtils.isNotBlank(setting.getCertificadoPass()))
                setting.setCertificadoPass(
                        ReversibleEncryption.decrypt(setting.getCertificadoPass(), Constantes.Verifactu.CETIFICADO_PASS_ENCRYPTION_KEY));

            setting.setNumeroInstalacion(paramGSBusiness.obtenerValor(PARAM_NUMERO_INSTALACION));

            valor = paramGSBusiness.obtenerValor(PARAM_PINTAR_QR);

            if (StringUtils.isNumeric(valor))
                setting.setPintarQR(Double.parseDouble(valor) != 0);
            else
                setting.setPintarQR(false);

            setting.setMailNotificacionExcepciones(paramGSBusiness.obtenerValor(PARAM_MAIL_NOTIFICACION_EXCEPCIONES));

            return setting;
        } catch (InvalidKeyException | NoSuchAlgorithmException | IllegalBlockSizeException | BadPaddingException | InvalidAlgorithmParameterException
                | NoSuchPaddingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void verify(SettingVFDTO dto) throws ApiException, RuleException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getUrlValidarFacturasVerificables()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_VERIFICABLES);

        if (StringUtils.isBlank(dto.getUrlValidarFacturasVerificablesTest()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_VERIFICABLES_TEST);

        if (StringUtils.isBlank(dto.getUrlValidarFacturasNoVerificables()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_NO_VERIFICABLES);

        if (StringUtils.isBlank(dto.getUrlValidarFacturasNoVerificablesTest()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_URL_VALIDAR_FACTURAS_NO_VERIFICABLES_TEST);

        if (StringUtils.isBlank(dto.getCertificadoRuta()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_CERTIFICADO_RUTA);

        if (StringUtils.isBlank(dto.getCertificadoPass()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_CERTIFICADO_PASS);

        if (StringUtils.isBlank(dto.getNumeroInstalacion()))
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_NUMERO_INSTALACION);

        if (dto.getNumeroInstalacion().length() > SettingVFDTO.NUMERO_INSTALACION_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0043, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTING_FIELD_NUMERO_INSTALACION,
                    dto.getNumeroInstalacion().length(), SettingVFDTO.NUMERO_INSTALACION_SIZE);

        // Si estamos trabajando en el entorno de producción es obligatorio que se pinte el QR
        if (!dto.isEntornoPruebas())
            dto.setPintarQR(true);

        if (StringUtils.isBlank(dto.getMailNotificacionExcepciones()))
            dto.setMailNotificacionExcepciones(MAIL_NOTIFICACION_EXCEPCIONES);
    }
}