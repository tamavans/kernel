package es.gossan.kernel.app.cc.abonados.business;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("penalizacionAbonadoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PenalizacionAbonadoCCBusiness extends AdapterBasicBusiness<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper>
        implements IPenalizacionAbonadoCCBusiness {

    private static final long serialVersionUID = -992259651246462573L;

    private IPenalizacionCCBusiness penalizacionCCBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PenalizacionAbonadoCCMapper penalizacionAbonadoCCDAO) {
        super.setDao(penalizacionAbonadoCCDAO);
    }

    @Override
    public void init() {

    }

    @Override
    protected void beforeCreate(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null || dto.getFecDesde() == null || dto.getIndTipo() == null || dto.getPenalizacion() == null
                || dto.getPenalizacion().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");

        if (dto.getFecIntro() == null)
            dto.setFecIntro(new Date());

        try {
            Long count = getDao().exists(dto);
            if (count != null && count.longValue() > 0) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Ya existe una penalización para el abonado");
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterCreate(PenalizacionAbonadoCCDTO dto, PenalizacionAbonadoCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [id: " + String.valueOf(created.getId()) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name() + "_ABONADO_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeFindById(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFindById(dto);
    }

    @Override
    protected void afterModify(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name() + "_ABONADO_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterDelete(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name() + "_ABONADO_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    public boolean exists(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException {
        Long total = null;
        try {
            total = getDao().exists(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return total != null && total.longValue() > 0;
    }

    @Override
    public Double calcularImportePenalizacion(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException, ApiException {

        Double importe = null;

        if (dto.getCodCliente() != null) {
            Double impuesto = conceptosBIBusiness.obtenerImpuesto(new ConceptosBIDTO(dto.getPenalizacion().getCodConcepto()),
                    clienteCCBusiness.obtenerCategoriaImpostiva(new ClienteCCDTO(dto.getCodCliente())),
                    clienteCCBusiness.obtenerZonaImpostiva(new ClienteCCDTO(dto.getCodCliente())));

            PenalizacionCCDTO penalizacion = null;
            try {
                penalizacion = penalizacionCCBusiness.findById(dto.getPenalizacion());
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            if (impuesto != null && impuesto.doubleValue() > 0) {
                importe = penalizacion.getNumImporte() * (1 + (impuesto.doubleValue() / 100));
            } else {
                importe = penalizacion.getNumImporte();
            }

            if (dto.getIndTipo().intValue() == PenalizacionAbonadoCCDTO.IMP_PRORRATEO) {
                importe = (importe / diasTotalesPenalizacion(dto)) * diasRestantePenalizacion(dto, fechaBaja);
            }
        }
        return importe;
    }

    @Override
    public Double calcularImportePenalizacionSinImpuestos(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException, ApiException {

        Double importe = null;

        if (dto.getCodCliente() != null) {
            PenalizacionCCDTO penalizacion = null;
            try {
                penalizacion = penalizacionCCBusiness.findById(dto.getPenalizacion());
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            importe = penalizacion.getNumImporte();

            if (dto.getIndTipo().intValue() == PenalizacionAbonadoCCDTO.IMP_PRORRATEO) {
                importe = (importe / diasTotalesPenalizacion(dto)) * diasRestantePenalizacion(dto, fechaBaja);
            }
        }
        return importe;
    }

    @Override
    public Date calcularFechaFinPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null)
            return null;
        LocalDate fecha = dto.getFecDesde().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (dto.getPenalizacion().getIndTipo().intValue() == 0) {
            fecha = fecha.plusDays(dto.getPenalizacion().getNumDuracion());
        } else {
            fecha = fecha.plusMonths(dto.getPenalizacion().getNumDuracion());
        }

        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @Override
    public Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto, Date fecha) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null)
            return null;

        // No podemos realizar el cálculo con una fecha anterior a la fecha de inicio de la penalización
        if (fecha.compareTo(dto.getFecDesde()) < 0)
            fecha = dto.getFecDesde();

        LocalDate fechaHasta = dto.getFecDesde().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (dto.getPenalizacion().getIndTipo().intValue() == 0) {
            fechaHasta = fechaHasta.plusDays(dto.getPenalizacion().getNumDuracion());
        } else {
            fechaHasta = fechaHasta.plusMonths(dto.getPenalizacion().getNumDuracion());
        }

        return ChronoUnit.DAYS.between(fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(), fechaHasta);
    }

    @Override
    public Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        return diasRestantePenalizacion(dto, new Date());
    }

    @Override
    public Long diasTotalesPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        return diasRestantePenalizacion(dto, dto.getFecDesde());
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

}
