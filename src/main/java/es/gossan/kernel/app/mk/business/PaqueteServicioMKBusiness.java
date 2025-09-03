package es.gossan.kernel.app.mk.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteServicioMKBusiness extends AdapterBasicBusiness<PaqueteServicioMKDTO, PaqueteServicioMKMapper>
        implements IPaqueteServicioMKBusiness {

    private static final long serialVersionUID = 1466771955351520130L;

    protected enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: En estos momentos ya dispone de una cuota vigente desde {0} con un coste {1} sobre el servicio {2} en este paquete
         */
        ERROR_1001("1001", "En estos momentos ya dispone de una cuota vigente desde {0} con un coste {1} sobre el servicio {2} en este paquete"), //
        /**
         * Description: Hay una cuota vigente hasta {0} con un coste {1} sobre el servicio {2} en este paquete. En estos casos, s\u00F3lo puede crear
         * la cuota con una fecha superior a la cuota vigente
         */
        ERROR_1002("1002",
                "Hay una cuota vigente hasta {0} con un coste {1} sobre el servicio {2} en este paquete. En estos casos, solo puede crear la cuota con una fecha superior a la cuota vigente"), //
        /**
         * Description: La Fecha Desde de la cuota no puede estar fuera de la vigencia del servicio ({{0}} - {{1}})
         */
        ERROR_1003("1003", "La Fecha Desde de la cuota no puede estar fuera de la vigencia del servicio ({{0}} - {{1}})"), //
        /**
         * Description: No se puede aplicar la baja con una fecha inferior a la fecha inicial ({0}) de la cuota
         */
        ERROR_1004("1004", "No se puede aplicar la baja con una fecha inferior a la fecha inicial ({0}) de la cuota"), //
        /**
         * Description: Es obligatorio informar la fecha de baja de la cuota
         */
        ERROR_1005("1005", "Es obligatorio informar la fecha de baja de la cuota"), //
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

    private static final String ID = "id";
    private static final String PAQUETE = "paquete";
    private static final String PAQUETE_ID = "paquete.id";
    private static final String SERVICIO = "servicio";
    private static final String SERVICIO_ID = "servicio.id";
    private static final String FEC_DESDE = "fecDesde";
    private static final String IMP_PRECIO = "impPrecio";

    private IServiciosMKBusiness serviciosMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);

        if (dto.getIndOpcional() == null) {
            dto.setIndOpcional(false); // si no se indica será obligatorio
        }

        if (Boolean.FALSE.equals(dto.getIndOpcional())) {
            // si es obligatorio
            dto.setIndVisible(true);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
        } else {
            if (dto.getNumCiclosAplicar() != null && dto.getNumCiclosAplicar().longValue() <= 0) {
                dto.setNumCiclosAplicar(null);
            }
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(false);
        }

        if (dto.getIndVisible() == null) {
            dto.setIndVisible(true);
        }

        if (dto.getServicio().getId() == null) {
            serviciosMKBusiness.create(dto.getServicio());
        }

        PaqueteServicioMKDTO item = new PaqueteServicioMKDTO();
        item.setPaquete(dto.getPaquete());
        item.setServicio(dto.getServicio());
        try {
            item = getDao().getById(item);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (dto.getFecDesde() == null) {
            try {
                dto.setFecDesde(new SimpleDateFormat(Constantes.DateFormat.EU_DATE).parse("01/01/" + (new GregorianCalendar()).get(Calendar.YEAR)));
            } catch (Exception ex) {
                dto.setFecDesde(new Date());
            }
        }

        if (item != null) {
            validarFechas(dto, item);
        }
    }

    private void validate(PaqueteServicioMKDTO dto) throws ApiException {
        // Que hacemos con el cod sec que es el id??
        if (dto.getPaquete() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE);
        if (dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE_ID);
        if (dto.getServicio() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO);
        if (dto.getServicio().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO_ID);
        if (dto.getImpPrecio() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, IMP_PRECIO);
    }

    private void validarFechas(PaqueteServicioMKDTO dto, PaqueteServicioMKDTO item) throws ApiException {
        if (item.getFecHasta() == null) {
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            DecimalFormat df = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1001, // Hay un servicio vigente desde {0} con un coste {1}
                    sdf.format(item.getFecDesde()), df.format(item.getImpPrecio()), item.getServicio().getName());
        }
        if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getFecHasta()) <= 0) {
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            DecimalFormat df = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1002, // hay un servicio vigente hasta {0} con un coste {1}.
                                                                                      // La fecha debe ser posterior a la fecha {2}
                    sdf.format(item.getFecDesde()), df.format(item.getImpPrecio()), item.getServicio().getName());
        }

        if (dto.getServicio() != null && item.getServicio().getFecDesde() != null && //
                (UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getServicio().getFecDesde()) < 0 //
                        || (item.getServicio().getFecHasta() != null //
                                && UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getServicio().getFecHasta()) > 0)) //
        ) { //
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1003, //
                    sdf.format(item.getServicio().getFecDesde()), sdf.format(item.getServicio().getFecHasta()));
        }
    }

    @Override
    protected void beforeModify(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (dto.getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, FEC_DESDE);

        validate(dto);

        if (dto.getNumCiclosAplicar() != null && dto.getNumCiclosAplicar().longValue() <= 0) {
            dto.setNumCiclosAplicar(null);
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(false);
        }

        if (dto.getIndOpcional() == null) {
            dto.setIndOpcional(false);
        }

        if (Boolean.FALSE.equals(dto.getIndOpcional())) {
            dto.setIndVisible(true);
        }

        if (dto.getIndVisible() == null) {
            dto.setIndVisible(true);
        }

        PaqueteServicioMKDTO item = new PaqueteServicioMKDTO();
        item.setPaquete(dto.getPaquete());
        item.setServicio(dto.getServicio());
        try {
            item = getDao().getById(item);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (item != null && item.getFecHasta() != null && UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getFecHasta()) <= 0) {
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            DecimalFormat df = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1002, sdf.format(item.getFecHasta()), df.format(item.getImpPrecio()),
                    dto.getServicio().getName());
        }
    }

    @Override
    protected PaqueteServicioMKDTO doModify(PaqueteServicioMKDTO dto) throws BusinessInternalException {
        if (dto.getFecOperacion() == null) {
            return super.doModify(dto);
        } else {
            dto.setFecOperacion(UtilsEnum.instance.limpiarFecha(dto.getFecOperacion()));

            dto.setFecHasta(dto.getFecOperacion());
            try {
                getDao().actualizarRegistroAnterior(dto);
            } catch (Exception ex) {
                throw new BusinessInternalException(ex.getMessage(), ex);
            }
            dto.setFecDesde(dto.getFecOperacion());
            dto.setFecHasta(null);

            return doCreate(dto);
        }
    }

    @Override
    protected void beforeDelete(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getId().longValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0005, ID);

        if (dto.getPaquete() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE);

        if (dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE_ID);

        if (dto.getServicio() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO);

        if (dto.getServicio().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO_ID);

        if (dto.getFecOperacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1005);

        boolean fecOperacionIsMinorThanFecDesde = UtilsEnum.instance.compararFechas(dto.getFecOperacion(), dto.getFecDesde()) < 0;
        if (fecOperacionIsMinorThanFecDesde) {
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, ClassErrorEnum.ERROR_1004, sdf.format(dto.getFecOperacion()));
        }
    }

    @Override
    protected void doDelete(PaqueteServicioMKDTO dto) throws BusinessInternalException {
        try {
            dto.setFecHasta(dto.getFecOperacion());
            getDao().actualizarRegistroAnterior(dto);
        } catch (Exception ex) {
            dto.setFecHasta(null);
            throw new BusinessInternalException(ex.getMessage(), ex);
        }
    }

    @Override
    protected void beforeFindById(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);
    }

    public void modifyAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (PaqueteServicioMKDTO item : servicios) {
                modify(item);
            }
        }
    }

    public void createAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (PaqueteServicioMKDTO item : servicios) {
                create(item);
            }
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarPorPaquete(PaqueteServicioMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getPaquete() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE);

        if (dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE_ID);

        if (dto.getPaquete().getId().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0005, PAQUETE_ID);

        try {
            getDao().borrarPorPaquete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public List<PaqueteServicioMKDTO> findByAbonadoPackages(PaqueteServicioMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (dto.getPaquete() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE);

        if (dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE_ID);

        if (dto.getPaquete().getId().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0005, PAQUETE_ID);

        try {
            return getDao().findByAbonadoPackages(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void borrarPorPaqueteServicio(PaqueteServicioMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getPaquete() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE);

        if (dto.getPaquete().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PAQUETE_ID);

        if (dto.getPaquete().getId().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0005, PAQUETE_ID);

        if (dto.getServicio() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO);

        if (dto.getServicio().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0002, SERVICIO_ID);

        if (dto.getServicio().getId().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_PAQUETE_SERVICIO_MK_BUSINESS, GenericErrorEnum.ERROR_0005, SERVICIO_ID);

        try {
            getDao().borrarPorPaqueteServicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }
}
