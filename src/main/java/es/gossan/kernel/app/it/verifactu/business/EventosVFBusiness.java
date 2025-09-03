package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.EventoVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.kernel.app.it.verifactu.mapper.EventosVFMapper;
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
public class EventosVFBusiness extends AdapterBasicBusiness<EventoVFDTO, EventoVFCriteriaDTO, EventosVFMapper> implements IEventosVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private static final FSync<Long, EventoVFDTO, EventoVFDTO> createSync = new FSync<>();
    private static final FSync<Long, EventoVFDTO, EventoVFDTO> updateSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public EventoVFDTO modify(EventoVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002, "id");

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return updateSync.execute(dto.getId(), dto, dtoSync -> super.modify(dtoSync, findById(dtoSync)));
    }

    @Override
    protected void beforeModify(EventoVFDTO dto, EventoVFDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        verify(dto);
    }

    @Override
    public void delete(EventoVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public EventoVFDTO create(EventoVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EVENTOS_FIELD_EMPRESA);

        // Solo es posible crear un evento al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getEmpresa().getId(), dto, super::create);
    }

    @Override
    protected void beforeCreate(EventoVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);
    }

    private void verify(EventoVFDTO dto) throws RuleException {
        if (dto.getFecha() == null)
            throw new RuleException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EVENTOS_FIELD_FECHA);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EVENTOS_FIELD_EMPRESA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EVENTOS_FIELD_TIPO);

        if (StringUtils.isBlank(dto.getXml()))
            throw new RuleException(ClassIdEnum.CLASS_EVENTOS_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EVENTOS_FIELD_XML);
    }

    @Override
    public EventoVFDTO getLast(EventoVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getLast(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public EventoVFDTO getFirst(EventoVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getFirst(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<EventoVFDTO> getEventosResumen(EventoVFDTO dto) throws GossanMapperException, SQLException, BusinessException {
        try {
            return getDao().getEventosResumen(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}