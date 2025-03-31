package es.gossan.kernel.app.it.verifactu.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.it.verifactu.mapper.ExcepcionesVFMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ExcepcionesVFBusiness extends AdapterBasicBusiness<ExcepcionVFDTO, ExcepcionVFDTO, ExcepcionesVFMapper>
        implements IExcepcionesVFBusiness {

    private static final long serialVersionUID = 6130004863332792178L;

    private static final Logger logger = LoggerFactory.getLogger(ExcepcionesVFBusiness.class);

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: Serie %s bloqueada por existir incidencias con VeriFactu
         */
        ERROR_1001("1001", "Serie %s bloqueada por existir incidencias con VeriFactu",
                FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_MESSAGE_SERIE_BLOQUEADA), //

        ;

        private final String code;
        private final String message;
        private final String languageTag;

        private ClassErrorEnum(String code, String message, String languageTag) {
            this.code = code;
            this.message = message;
            this.languageTag = languageTag;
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

        @Override
        public String getLanguageTag() {
            return languageTag;
        }
    }

    private INumSerieBIBusiness numSerieBIBusiness;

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
        dto.setNotificarSoporte(oldDto.getNotificarSoporte());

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

        if (dto.getNotificarSoporte() == null)
            dto.setNotificarSoporte(false);

        if (dto.getNumeroOcurrencias() == null)
            dto.setNumeroOcurrencias(1);

        verify(dto);

        // Todas las excepciones se registran también en el log.
        if (logger.isErrorEnabled())
            logger.error(dto.toString());
    }

    private void verify(ExcepcionVFDTO dto) throws RuleException, BusinessException {
        if (dto.getEmpresa() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_EMPRESA);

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

        if (dto.getNumeroOcurrencias() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_NUMERO_OCURRENCIAS);
    }

    @Override
    public void persistir(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        verifyPersistirResolver(dto);

        List<ExcepcionVFDTO> listExcepcion = findPersistirResolver(dto);

        if (listExcepcion.isEmpty())
            create(dto);
        else if (listExcepcion.size() == 1) {
            dto = listExcepcion.get(0);
            dto.setNumeroOcurrencias(dto.getNumeroOcurrencias() + 1);
            modify(dto);
        } else
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Existen %s notificaciones del tipo %s para la empresa %s",
                    listExcepcion.size(), dto.getTipo().name(), dto.getEmpresa()));
    }

    @Override
    public void rosolver(ExcepcionVFDTO dto) throws RuleException, BusinessException, ApiException {
        verifyPersistirResolver(dto);

        List<ExcepcionVFDTO> listExcepcion = findPersistirResolver(dto);

        if (listExcepcion.isEmpty()) {
            // No hacemos nada
        } else if (listExcepcion.size() == 1) {
            dto = listExcepcion.get(0);
            dto.setResuelta(true);
            modify(dto);
        } else
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Existen %s notificaciones del tipo %s para la empresa %s",
                    listExcepcion.size(), dto.getTipo().name(), dto.getEmpresa()));
    }

    private void verifyPersistirResolver(ExcepcionVFDTO dto) throws RuleException, BusinessException {
        if (dto.getEmpresa() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_EMPRESA);

        if (dto.getTipo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0037, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_EXCEPCIONES_FIELD_TIPO);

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
    }

    private List<ExcepcionVFDTO> findPersistirResolver(ExcepcionVFDTO dto) throws BusinessException, RuleException, ApiException {
        ExcepcionVFDTO excepcionFilter = new ExcepcionVFDTO();

        excepcionFilter.setEmpresa(dto.getEmpresa());
        excepcionFilter.setTipo(dto.getTipo());
        excepcionFilter.setComunicacion(dto.getComunicacion());
        excepcionFilter.setRegistro(dto.getRegistro());
        excepcionFilter.setEvento(dto.getEvento());
        excepcionFilter.setResuelta(false);

        return find(excepcionFilter);
    }

    /**
     * @throws RuleException
     *             Si la serie está bloquedada y el parámetro <code>throwException</code> es true.
     */
    @Override
    public boolean serieBloqueada(NumSerieBIDTO numSerie, boolean throwException) throws BusinessException, RuleException, ApiException {
        List<NumSerieBIDTO> listSeriesBloqueadas = new ArrayList<>();

        // Las excepciones de tipo CERTIFICADO no permiten el paso a cobros.
        ExcepcionVFDTO excepcionFilter = new ExcepcionVFDTO();

        excepcionFilter.setResuelta(false);
        excepcionFilter.setTipo(ExcepcionVFTipoEnum.CERTIFICADO);

        List<ExcepcionVFDTO> listExcepcionCertificado = find(excepcionFilter);

        if (listExcepcionCertificado != null && !listExcepcionCertificado.isEmpty()) {
            List<NumSerieBIDTO> listNumSerie = numSerieBIBusiness.findAll(null);

            listSeriesBloqueadas.addAll(listNumSerie.stream()
                    .filter(numSerieLoop -> listExcepcionCertificado.stream()
                            .filter(excepcionLoop -> excepcionLoop.getEmpresa().getId().equals(numSerieLoop.getEmpresa().getId())).count() > 0)
                    .toList());
        }

        boolean serieBloqueada = listSeriesBloqueadas.stream().anyMatch(numSerieLoop -> numSerieLoop.getId().equals(numSerie.getId()));

        if (serieBloqueada && throwException)
            throw new RuleException(ClassIdEnum.CLASS_0037, ClassErrorEnum.ERROR_1001, StringUtils.defaultString(numSerie.getName()));

        return serieBloqueada;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

}