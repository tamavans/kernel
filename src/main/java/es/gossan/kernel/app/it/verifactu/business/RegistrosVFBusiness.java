package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.RegistrosVFMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RegistrosVFBusiness extends AdapterBasicBusiness<RegistroVFDTO, RegistroVFCriteriaDTO, RegistrosVFMapper>
        implements IRegistrosVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private static final FSync<Long, RegistroVFDTO, RegistroVFDTO> createSync = new FSync<>();
    private static final FSync<Long, RegistroVFDTO, RegistroVFDTO> updateSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public RegistroVFDTO modify(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002, "id");

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return updateSync.execute(dto.getId(), dto, dtoSync -> super.modify(dtoSync, findById(dtoSync)));
    }

    @Override
    protected void beforeModify(RegistroVFDTO dto, RegistroVFDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        verify(dto);
    }

    @Override
    public void delete(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public RegistroVFDTO create(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002, "id");

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_FACTURA);

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getEmpresa().getId(), dto, super::create);
    }

    @Override
    protected void beforeCreate(RegistroVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);
    }

    private void verify(RegistroVFDTO dto) throws RuleException {
        if (dto.getFecha() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_FECHA);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_EMPRESA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_TIPO);

        if (dto.getFactura() == null || dto.getFactura().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_FACTURA);

        if (StringUtils.isBlank(dto.getXml()))
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_XML);

        if (dto.getProceso() == null)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_PROCESO);

        if (StringUtils.isNotBlank(dto.getDescripcionError()) && dto.getDescripcionError().length() > RegistroVFDTO.DESCRIPCION_MAX_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0034, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_REGISTROS_FIELD_DESCRIPCION_ERROR,
                    dto.getDescripcionError().length(), RegistroVFDTO.DESCRIPCION_MAX_SIZE);
    }

    @Override
    public RegistroVFDTO getLast(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getLast(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public RegistroVFDTO getFirst(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getFirst(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<RegistroVFDTO> forComunicar(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().forComunicar(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long getNextSequenceValue() throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getNextSequenceValue();
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<RegistroVFDTO> view(RegistroVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().view(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<RegistroVFDTO> getRegistrosResumen(RegistroVFDTO dto) throws GossanMapperException, SQLException, BusinessException {
        try {
            return getDao().getRegistrosResumen(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}