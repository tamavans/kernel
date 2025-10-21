package es.gossan.kernel.app.bi.facturacion.business;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.helpers.cert.CertUtils;
import es.gossan.helpers.encryption.SecureEncryptionUtils;
import es.gossan.kernel.app.bi.facturacion.mapper.EmpresaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.IObfuscatedFileService;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmpresaBIBusiness extends AdapterBasicBusiness<EmpresaBIDTO, EmpresaBIMapper> implements IEmpresaBIBusiness {

    private static final long serialVersionUID = 6369479330993314307L;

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

    private static final String CIF_ES = "ES";
    private static final int MAX_LENGTH_10 = 10;
    private static final int MAX_LENGTH_20 = 20;
    private static final int MAX_LENGTH_200 = 200;
    private static final int MAX_LENGTH_500 = 500;
    private static final int MIN_PASS_LENGTH = 15;

    private transient IObfuscatedFileService obfuscatedFileService;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(EmpresaBIDTO dto) throws RuleException, BusinessException {
        try {
            int stringLength;

            if (StringUtils.isBlank(dto.getName()))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_NAME)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_NAME), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));

            if (StringUtils.isBlank(dto.getCif()))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CIF)));

            if (dto.getCif().indexOf(CIF_ES, 0) == -1)
                dto.setCif(CIF_ES.concat(dto.getCif()));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCif())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CIF), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));

            if (StringUtils.isBlank(dto.getDomicilio()))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_DOMICILIO)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getDomicilio())) > MAX_LENGTH_500)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_DOMICILIO),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_500)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getWeb())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_WEB), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getMail())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_MAIL), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTelefono())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_TELEFONO), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getFax())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_FAX), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getPersonaContacto())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_PERSONA_CONTACTO),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getLogo())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_LOGO), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getNombreCorporativo())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_NOMBRE_CORPORATIVO),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_200)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCalle())) > MAX_LENGTH_200)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CALLE), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCodigoPostal())) > MAX_LENGTH_10)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CODIGO_POSTAL),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_10)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getProvincia())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_PROVINCIA),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getLocalidad())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_LOCALIDAD),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getPais())) > MAX_LENGTH_20)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_PAIS), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtXmlConfigMail())) > MAX_LENGTH_500)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CONFIGURACION_MAIL),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_500)));

            // En UserData almacenamos el certificado
            if (dto.getUserData() != null) {
                if (StringUtils.isBlank(dto.getCertificadoNombre()))
                    throw new RuleException(ClassIdEnum.CLASS_EMPRESA_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_NOMBRE);

                if (StringUtils.isBlank(dto.getCertificadoPass()))
                    throw new RuleException(ClassIdEnum.CLASS_EMPRESA_BI_BUSINESS, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_PASS);

                if (dto.getCertificadoNombre().length() > EmpresaBIDTO.CERTIFICADO_NAME_SIZE)
                    throw new RuleException(ClassIdEnum.CLASS_EMPRESA_BI_BUSINESS, GenericErrorEnum.ERROR_0007,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_NOMBRE, dto.getCertificadoNombre().length(),
                            EmpresaBIDTO.CERTIFICADO_NAME_SIZE);

                if (dto.getCertificadoPass().length() > EmpresaBIDTO.CERTIFICADO_PASS_SIZE)
                    throw new RuleException(ClassIdEnum.CLASS_EMPRESA_BI_BUSINESS, GenericErrorEnum.ERROR_0007,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_PASS, dto.getCertificadoPass().length(),
                            EmpresaBIDTO.CERTIFICADO_PASS_SIZE);

                if (!UtilsEnum.instance.validPassword(dto.getCertificadoPass(), true, true, true, true, MIN_PASS_LENGTH))
                    throw new RuleException(ClassIdEnum.CLASS_EMPRESA_BI_BUSINESS, ClassErrorEnum.ERROR_1001,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_BI_EMPRESA_FIELD_CERTIFICADO_PASS, MIN_PASS_LENGTH);

                if (!CertUtils.validatePKCS12((byte[]) dto.getUserData(), dto.getCertificadoPass()))
                    throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, ClassErrorEnum.ERROR_1002);
            }

            if (getDao().exists(dto) > 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));

        } catch (GossanMapperException | SQLException | KeyStoreException | NoSuchAlgorithmException | CertificateException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (IOException e) {
            throw new RuleException(ClassIdEnum.CLASS_SETTINGS_VF_BUSINESS, ClassErrorEnum.ERROR_1003);
        }
    }

    @Override
    protected void beforeCreate(EmpresaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        initialize(dto, null);

        validate(dto);

        afterValidate(dto);
    }

    @Override
    protected void beforeModify(EmpresaBIDTO dto, EmpresaBIDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        initialize(dto, null);

        validate(dto);

        afterValidate(dto);
    }

    @Override
    protected void beforeDelete(EmpresaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void afterValidate(EmpresaBIDTO dto) throws BusinessException {
        encriptCertificadoPass(dto);
    }

    private void encriptCertificadoPass(EmpresaBIDTO dto) throws BusinessException {
        if (StringUtils.isNotBlank(dto.getCertificadoPass())) {
            try {
                dto.setCertificadoPass(SecureEncryptionUtils.encrypt(dto.getCertificadoPass(), Constantes.Security.PASS_ENCRYPTION_KEY));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    protected void afterFind(List<EmpresaBIDTO> list, EmpresaBIDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        if (list != null && !list.isEmpty()) {
            for (EmpresaBIDTO empresaLoop : list) {
                decryptCertificadoPass(empresaLoop);
            }
        }
    }

    private void decryptCertificadoPass(EmpresaBIDTO empresaLoop) throws BusinessException {
        if (StringUtils.isNotBlank(empresaLoop.getCertificadoPass())) {
            try {
                empresaLoop
                        .setCertificadoPass(SecureEncryptionUtils.decrypt(empresaLoop.getCertificadoPass(), Constantes.Security.PASS_ENCRYPTION_KEY));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    protected void afterFindAll(List<EmpresaBIDTO> list) throws RuleException, BusinessException {
        super.afterFindAll(list);

        if (list != null && !list.isEmpty()) {
            for (EmpresaBIDTO empresaLoop : list) {
                decryptCertificadoPass(empresaLoop);
            }
        }
    }

    @Override
    protected void afterFindById(EmpresaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null)
            decryptCertificadoPass(dto);
    }

    @Override
    public EmpresaBIDTO create(EmpresaBIDTO dto) throws BusinessException, RuleException, ApiException {
        throw new UnsupportedOperationException("Usar método con firma \"EmpresaBIDTO create(EmpresaBIDTO dto, byte[] certificado)\"");
    }

    @Override
    public EmpresaBIDTO create(EmpresaBIDTO dto, byte[] certificado) throws BusinessException, RuleException, ApiException {
        dto.setUserData(certificado);

        EmpresaBIDTO empresa = super.create(dto);

        if (StringUtils.isNotBlank(dto.getCertificadoNombre())) {
            if (certificado == null)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "certificado"));
            else
                obfuscatedFileService.save(EmpresaBIBusiness.class.getSimpleName() + empresa.getId(), new ByteArrayInputStream(certificado));
        }

        dto.setUserData(null);

        return empresa;
    }

    @Override
    public EmpresaBIDTO modify(EmpresaBIDTO dto) throws BusinessException, RuleException, ApiException {
        throw new UnsupportedOperationException("Usar método con firma \"EmpresaBIDTO modify(EmpresaBIDTO dto, byte[] certificado)\"");
    }

    @Override
    public EmpresaBIDTO modify(EmpresaBIDTO dto, byte[] certificado) throws BusinessException, RuleException, ApiException {
        dto.setUserData(certificado);

        EmpresaBIDTO empresa = super.modify(dto, findById(dto));

        if (StringUtils.isBlank(dto.getCertificadoNombre())) {
            if (obfuscatedFileService.exists(EmpresaBIBusiness.class.getSimpleName() + empresa.getId()))
                obfuscatedFileService.delete(EmpresaBIBusiness.class.getSimpleName() + empresa.getId());
        } else {
            if (certificado == null) {
                if (!obfuscatedFileService.exists(EmpresaBIBusiness.class.getSimpleName() + empresa.getId()))
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "certificado"));
            } else {
                obfuscatedFileService.save(EmpresaBIBusiness.class.getSimpleName() + empresa.getId(), new ByteArrayInputStream(certificado));
            }
        }

        dto.setUserData(null);

        return empresa;
    }

    @Override
    protected void afterDelete(EmpresaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        if (obfuscatedFileService.exists(EmpresaBIBusiness.class.getSimpleName() + dto.getId()))
            obfuscatedFileService.delete(EmpresaBIBusiness.class.getSimpleName() + dto.getId());
    }

    private void initialize(EmpresaBIDTO dto, @Nullable EmpresaBIDTO oldDto) {
        // Create
        if (oldDto == null) {
            // En UserData almacenamos el certificado
            if (dto.getUserData() == null) {
                dto.setCertificadoNombre(null);
                dto.setCertificadoPass(null);
            }
        } else {
            // En UserData almacenamos el certificado
            if (dto.getUserData() == null
                    && (StringUtils.isNotBlank(dto.getCertificadoNombre()) || StringUtils.isNotBlank(dto.getCertificadoPass()))) {
                dto.setCertificadoNombre(oldDto.getCertificadoNombre());
                dto.setCertificadoPass(oldDto.getCertificadoPass());
            }
        }
    }

    @Override
    public Path getCertificadoRuta(EmpresaBIDTO dto) throws BusinessException {
        return obfuscatedFileService.getPath(EmpresaBIBusiness.class.getSimpleName() + dto.getId());
    }

    public void setObfuscatedFileService(IObfuscatedFileService obfuscatedFileService) {
        this.obfuscatedFileService = obfuscatedFileService;
    }
}
