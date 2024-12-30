package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;

@Scope("prototype")
public class IncidenciaDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = LoggerFactory.getLogger(IncidenciaDevolucionDecorator.class);

    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    private Long estado = null;
    private String descripcion = null;
    private Long asignacion = null;
    private Long trabajo = null;
    private Long prioridad = null;
    private Long tipo = null;

    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_INCIDENCIA_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            IncidenciasPasosSPDTO incidencia = new IncidenciasPasosSPDTO();

            incidencia.setIncidencia(new IncidenciasSPDTO());
            incidencia.getIncidencia().setCliente(new ClienteCCDTO(dto.getCartera().getCodCliente()));
            incidencia.getIncidencia().setAbonado(new AbonadosCCDTO());

            if (dto.getCartera().getFactura() != null)
                incidencia.getIncidencia().setFactura(dto.getCartera().getFactura());

            incidencia.setTxtDescripcion(descripcion);

            incidencia.setEstado(new EstadosSPDTO());
            if (estado != null)
                incidencia.getEstado().setId(estado);

            incidencia.setTrabajo(new TrabajosSPDTO());
            if (trabajo != null)
                incidencia.getTrabajo().setId(trabajo);

            incidencia.setPrioridad(new PrioridadesSPDTO());
            if (prioridad != null)
                incidencia.getPrioridad().setId(prioridad);

            incidencia.setTipo(new TiposSPDTO());
            if (tipo != null)
                incidencia.getTipo().setId(tipo);

            if (asignacion != null) {
                incidencia.setAsignaciones(Arrays.asList(new AsignacionesSPDTO(asignacion)));
            }

            incidenciasPasosSPBusiness.create(incidencia);

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));
            intro.setCodIncidencia(incidencia.getIncidencia().getId());
            introCarteraCOBusiness.updateIncidencia(intro);
        }
        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_DEFECTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descripcion = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                estado = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            estado = EstadosSPEnum.INICIAL.getValue();
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                asignacion = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                trabajo = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_PRIORID, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                prioridad = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tipo = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }
}
