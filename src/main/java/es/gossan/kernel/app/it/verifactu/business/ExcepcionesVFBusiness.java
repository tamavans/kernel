package es.gossan.kernel.app.it.verifactu.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.it.verifactu.mapper.ExcepcionesVFMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ExcepcionesVFBusiness extends AdapterBasicBusiness<ExcepcionVFDTO, ExcepcionesVFMapper> implements IExcepcionesVFBusiness {

    private static final long serialVersionUID = 6130004863332792178L;

    private static final Logger logger = LoggerFactory.getLogger(ExcepcionesVFBusiness.class);

    private static final FSync<Long, ExcepcionVFDTO, ExcepcionVFDTO> updateSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public ExcepcionVFDTO modify(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002, "id");

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return updateSync.execute(dto.getId(), dto, dtoSync -> super.modify(dtoSync, findById(dtoSync)));
    }

    @Override
    protected void beforeModify(ExcepcionVFDTO dto, ExcepcionVFDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        dto.setFecha(oldDto.getFecha());
        dto.setComunicacion(oldDto.getComunicacion());
        dto.setEvento(oldDto.getEvento());
        dto.setRegistro(oldDto.getRegistro());
        dto.setDescripcion(oldDto.getDescripcion());
        dto.setDetalle(oldDto.getDetalle());
        dto.setTipo(oldDto.getTipo());

        verify(dto);

        // Todas las excepciones se registran también en el log.
        if (logger.isErrorEnabled())
            logger.error(dto.toString());
    }

    @Override
    public void delete(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    protected void beforeCreate(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setFecha(new Date());
        dto.setResuelta(false);

        verify(dto);

        // Todas las excepciones se registran también en el log.
        if (logger.isErrorEnabled())
            logger.error(dto.toString());
    }

    private void verify(ExcepcionVFDTO dto) throws RuleException, BusinessException {
        if (dto.getFecha() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_FECHA);

        int count = 0;

        if (dto.getComunicacion() == null || dto.getComunicacion().getId() == null)
            count++;

        if (dto.getRegistro() == null || dto.getRegistro().getId() == null)
            count++;

        if (dto.getEvento() == null || dto.getEvento().getId() == null)
            count++;

        if (count > 1)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    String.format(Constantes.BusinessExceptionCause.SOLO_ES_POSIBLE_ESTABLECER_UNO_DE_LOS_SIGUIENTES_CAMPOS_AL_MISMO_TIEMPO,
                            "comunicacion, registro o evento"));

        if (StringUtils.isBlank(dto.getDescripcion()))
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_DESCRIPCION, dto.getDescripcion().length(),
                    ExcepcionVFDTO.DESCRIPCION_SIZE);

        if (dto.getResuelta() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_RESUELTA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_TIPO);
    }

}