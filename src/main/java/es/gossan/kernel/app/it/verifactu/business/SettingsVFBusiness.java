package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.app.it.verifactu.SettingVFModoTrabajoEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.helpers.encryption.ReversibleEncryption;
import es.gossan.kernel.app.it.verifactu.mapper.SettingsVFMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SettingsVFBusiness extends AdapterBasicBusiness<SettingVFDTO, SettingsVFMapper> implements ISettingsVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private static final FSync<String, SettingVFDTO, SettingVFDTO> createSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public SettingVFDTO modify(SettingVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public void delete(SettingVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public SettingVFDTO create(SettingVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getIdEmisorFactura()))
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_ID_EMISOR_FACTURA);

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getIdEmisorFactura(), dto, super::create);
    }

    @Override
    protected void beforeCreate(SettingVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);

        afterVerify(dto);
    }

    @Override
    protected SettingVFDTO doCreate(SettingVFDTO dto) throws BusinessInternalException {
        // Buscamos la última configuración del emisor de factura.
        SettingVFDTO filter = new SettingVFDTO();
        filter.setIdEmisorFactura(dto.getIdEmisorFactura());

        SettingVFDTO dtoOld;
        try {
            dtoOld = getDao().getLast(filter);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        // Si existe una configuración previa establecemos la fecha hasta.
        if (dtoOld != null) {
            dtoOld.setFecHasta(dto.getFecDesde());

            try {
                doModify(dtoOld);
            } catch (BusinessInternalException e) {
                errOracle(e);

                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
            }
        }

        // Creamos la nueva configuración.
        try {
            return super.doCreate(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
    }

    private void verify(SettingVFDTO dto) throws RuleException {
        if (dto.getModoTrabajo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_MODO_TRABAJO);

        if (dto.getModoTrabajo() == SettingVFModoTrabajoEnum.VERIFACTU) {
            if (StringUtils.isBlank(dto.getCertificadoRuta()))
                throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_CERTIFICADO_RUTA);

            if (StringUtils.isBlank(dto.getCertificadoPass()))
                throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                        FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_CERTIFICADO_PASS);
        }

        if (dto.getIdEmisorFactura().length() > SettingVFDTO.ID_EMISOR_FACTURA_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_ID_EMISOR_FACTURA,
                    dto.getIdEmisorFactura().length(), SettingVFDTO.ID_EMISOR_FACTURA_SIZE);

        if (StringUtils.isNotBlank(dto.getCertificadoRuta()) && dto.getCertificadoRuta().length() > SettingVFDTO.CERTIFICADO_RUTA_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_CERTIFICADO_RUTA,
                    dto.getCertificadoRuta().length(), SettingVFDTO.CERTIFICADO_RUTA_SIZE);

        if (StringUtils.isNotBlank(dto.getCertificadoPass()) && dto.getCertificadoPass().length() > SettingVFDTO.CERTIFICADO_PASS_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_SETTINGS_FIELD_CERTIFICADO_PASS,
                    dto.getCertificadoPass().length(), SettingVFDTO.CERTIFICADO_PASS_SIZE);
    }

    private void afterVerify(SettingVFDTO dto) throws BusinessException {
        dto.setFecDesde(new Date());
        dto.setFecHasta(null);

        if (StringUtils.isNotBlank(dto.getCertificadoPass())) {
            try {
                dto.setCertificadoPass(ReversibleEncryption.encrypt(dto.getCertificadoPass(), Constantes.Verifactu.CETIFICADO_PASS_ENCRYPTION_KEY));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    public List<SettingVFDTO> getDistinctIdEmisorFactura() throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getDistinctIdEmisorFactura();
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public SettingVFDTO getLast(SettingVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getLast(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

}