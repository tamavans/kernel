package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.ComunicacionesVFMapper;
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
public class ComunicacionesVFBusiness extends AdapterBasicBusiness<ComunicacionVFDTO, ComunicacionVFCriteriaDTO, ComunicacionesVFMapper>
        implements IComunicacionesVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private static final FSync<Long, ComunicacionVFDTO, ComunicacionVFDTO> createSync = new FSync<>();
    private static final FSync<Long, ComunicacionVFDTO, ComunicacionVFDTO> updateSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public ComunicacionVFDTO modify(ComunicacionVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002, "id");

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return updateSync.execute(dto.getId(), dto, dtoSync -> super.modify(dtoSync, findById(dtoSync)));
    }

    @Override
    protected void beforeModify(ComunicacionVFDTO dto, ComunicacionVFDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        verify(dto);
    }

    @Override
    public void delete(ComunicacionVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public ComunicacionVFDTO create(ComunicacionVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0001);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_EMPRESA);

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getEmpresa().getId(), dto, super::create);
    }

    @Override
    protected void beforeCreate(ComunicacionVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);
    }

    private void verify(ComunicacionVFDTO dto) throws RuleException {
        if (dto.getFecha() == null)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_FECHA);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_EMPRESA);

        if (dto.getProceso() == null)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_PROCESO);

        if (StringUtils.isNotBlank(dto.getAddress()) && dto.getAddress().length() > ComunicacionVFDTO.ADDRESS_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_ADDRESS, dto.getAddress().length(),
                    ComunicacionVFDTO.ADDRESS_SIZE);

        if (dto.getRespuestaProcesada() == null)
            throw new RuleException(ClassIdEnum.CLASS_0035, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_COMUNICACIONES_FIELD_RESPUESTA_PROCESADA);
    }

    @Override
    public List<ComunicacionVFDTO> forComunicar(ComunicacionVFCriteriaDTO criteria) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().forComunicar(criteria);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<ComunicacionVFDTO> forProcesarRespuesta(ComunicacionVFCriteriaDTO criteria) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().forProcesarRespuesta(criteria);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

}