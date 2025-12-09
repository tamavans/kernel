package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.it.verifactu.mapper.ModosTrabajoVFMapper;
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
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ModosTrabajoVFBusiness extends AdapterBasicBusiness<ModoTrabajoVFDTO, ModosTrabajoVFMapper> implements IModosTrabajoVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: No se ha podido obtener el modo de trabajo VeriFactu para la fecha %s
         */
        ERROR_1001("1001", FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_MODOS_TRABAJO_MESSAGE_MODO_TRABAJO_EMPTY_FECHA), //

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

    private static final FSync<Long, ModoTrabajoVFDTO, ModoTrabajoVFDTO> createSync = new FSync<>();

    private ISettingsVFBusiness settingsVFBusiness;

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public void delete(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public ModoTrabajoVFDTO create(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_MODOS_TRABAJO_VF_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_MODOS_TRABAJO_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_MODOS_TRABAJO_FIELD_EMPRESA);

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getEmpresa().getId(), dto, super::create);
    }

    @Override
    protected void beforeCreate(ModoTrabajoVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);

        afterVerify(dto);
    }

    @Override
    protected ModoTrabajoVFDTO doCreate(ModoTrabajoVFDTO dto) throws BusinessInternalException {
        // Buscamos la última configuración del emisor de factura.
        ModoTrabajoVFDTO filter = new ModoTrabajoVFDTO();
        filter.setEmpresa(dto.getEmpresa());

        ModoTrabajoVFDTO lastDto;
        try {
            lastDto = getDao().getLast(filter);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        // Si existe una configuración previa establecemos la fecha hasta.
        if (lastDto != null) {
            Calendar fecDesde = Calendar.getInstance();
            fecDesde.setTime(dto.getFecDesde());

            Calendar fecDesdeLast = Calendar.getInstance();
            fecDesdeLast.setTime(lastDto.getFecDesde());

            if (lastDto.getModoTrabajo() == dto.getModoTrabajo())
                return lastDto;

            boolean create = true;

            // Si la nueva fecDesde es mayor que la del último registro tenemos que actualizar el último registro y crear uno nuevo, en
            // otro caso, actualizamos el último registro y no creamos.
            if (dto.getFecDesde().compareTo(fecDesdeLast.getTime()) > 0) {

                // Si estamos trabajando en modo VeriFactu tenemos que completar el año para pasar a modo NO VeriFactu.
                if (lastDto.getModoTrabajo() == ModoTrabajoVFEnum.VERIFACTU //
                        && dto.getModoTrabajo() == ModoTrabajoVFEnum.NO_VERIFACTU) {

                    Calendar fecDesdeNew = Calendar.getInstance();

                    fecDesdeNew.set(fecDesdeLast.get(Calendar.YEAR) + 1, 0, 1, 0, 0, 0);

                    dto.setFecDesde(fecDesdeNew.getTime());
                }

                lastDto.setFecHasta(dto.getFecDesde());

                create = true;
            } else {
                lastDto.setModoTrabajo(dto.getModoTrabajo());

                create = false;
            }

            try {
                if (create) {
                    doModify(lastDto);
                } else {
                    return doModify(lastDto);
                }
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

    private void verify(ModoTrabajoVFDTO dto) throws RuleException {
        if (dto.getModoTrabajo() == null)
            throw new RuleException(ClassIdEnum.CLASS_MODOS_TRABAJO_VF_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_MODOS_TRABAJO_FIELD_MODO_TRABAJO);
    }

    private void afterVerify(ModoTrabajoVFDTO dto) {
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(UtilsEnum.instance.addDate(new Date(), 1)));
        dto.setFecHasta(null);
    }

    @Override
    public ModoTrabajoVFDTO getLast(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getLast(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public ModoTrabajoVFDTO getFirst(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getFirst(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * @throws RuleException
     *             Si no existe modo de trabajo para la fecha indicada y dicha fecha es posterior o igual 01/01/2026
     */
    @Override
    public ModoTrabajoVFEnum modoTrabajoParaFecha(EmpresaBIDTO empresa, Date date) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(empresa, "empresa");
        Objects.requireNonNull(empresa.getId(), "empresa.id");
        Objects.requireNonNull(date, "date");

        List<ModoTrabajoVFDTO> listModoTrabajo = find(ModoTrabajoVFDTO.builder().empresa(empresa).build());

        // Ordenamos de mayor a menor fecDesde.
        listModoTrabajo.sort((modoTrabajo1, modoTrabajo2) -> (modoTrabajo1.getFecDesde().compareTo(modoTrabajo2.getFecDesde())));

        // Búscamos el registro cuya fecha esté entre [fecDesde,fecHasta).
        ModoTrabajoVFDTO modoTrabajo = listModoTrabajo.stream()
                .filter(modoTrabajoLoop -> dentroPeriodo(modoTrabajoLoop.getFecDesde(), modoTrabajoLoop.getFecHasta(), date)).findFirst()
                .orElse(null);

        // Si no existe ningún modo de trabajo el sistema no está trabajando con VeriFactu en la fecha de emisión de la factura.
        if (modoTrabajo == null) {
            // Todas las facturas emitidas desde la fecha inicio de verifactu tienen que tener asociada una empresa con modo de trabajo VeriFactu.
            if (date.compareTo(settingsVFBusiness.recuperar().getFechaInicio()) >= 0)
                throw new RuleException(ClassIdEnum.CLASS_MODOS_TRABAJO_VF_BUSINESS, ClassErrorEnum.ERROR_1001,
                        new SimpleDateFormat(Constantes.DateFormat.EU_DATE).format(date));
            else
                return null;
        } else {
            return modoTrabajo.getModoTrabajo();
        }
    }

    public boolean dentroPeriodo(Date fechaInicio, Date fechaFin, Date fecha) {
        if (fechaFin == null) {
            Calendar calendar = Calendar.getInstance();
            calendar.set(4000, 0, 1);
            fechaFin = calendar.getTime();
        }

        return (fecha.compareTo(fechaInicio) >= 0 && fecha.compareTo(fechaFin) < 0);
    }

    @Nullable
    @Override
    public Date nextFechaFinRemisionVoluntaria() throws BusinessException, RuleException, ApiException {
        Date fechaFinRemisionVoluntaria = null;

        List<ModoTrabajoVFDTO> listModoTrabajo = findAll(null);

        // Ordeno por id ascendiente
        listModoTrabajo.sort((ModoTrabajoVFDTO a, ModoTrabajoVFDTO b) -> a.getId().compareTo(b.getId()));

        int index = 0;

        // Busco el modo trabajo en vigor
        while (index < listModoTrabajo.size()
                && !dentroPeriodo(listModoTrabajo.get(index).getFecDesde(), listModoTrabajo.get(index).getFecHasta(), new Date())) {
            index++;
        }

        // Desde el modo de trabajo en vigor busco la próxima fecha final de remisión voluntaria
        while (index < listModoTrabajo.size()) {
            if (listModoTrabajo.get(index).getModoTrabajo() == ModoTrabajoVFEnum.VERIFACTU
                    && (fechaFinRemisionVoluntaria == null || fechaFinRemisionVoluntaria.equals(listModoTrabajo.get(index).getFecDesde()))) {
                fechaFinRemisionVoluntaria = listModoTrabajo.get(index).getFecHasta();
            }

            index++;
        }

        return fechaFinRemisionVoluntaria == null ? null : UtilsEnum.instance.addDate(fechaFinRemisionVoluntaria, -1);
    }

    public void setSettingsVFBusiness(ISettingsVFBusiness settingsVFBusiness) {
        this.settingsVFBusiness = settingsVFBusiness;
    }
}