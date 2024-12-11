package es.gossan.kernel.app.st.personalizacion.acciones.abonados;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.STTipoAccionEnum;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EnvioNotificacionInicidenciaDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.kernel.app.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.kernel.app.sp.data.business.IAsignacionesSPBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

public abstract class BasicAccionAltaAbonado extends AccionGenericaAbonado {

    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.realizarAccion(dto);
        Logger logger = LoggerFactory.getLogger(BasicAccionAltaAbonado.class);

        logger.info("Dentro de Accion Alta abonado: " + ((dto.getPaquete() == null) ? "{}" : String.valueOf(dto.getPaquete().getId())));
        if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            List<PaqueteIncidenciaMKDTO> list = paqueteIncidenciaMKBusiness
                    .find(new PaqueteIncidenciaMKDTO().setIdObject(dto.getPaquete().getId()).setIndAccionObject(STTipoAccionEnum.ALTA.getValue()));
            logger.info("busqueda finalizada: " + (list == null ? "{}" : String.valueOf(list.size())));
            if (list != null) {
                dto.setNotificaciones(new ArrayList<>());
                for (PaqueteIncidenciaMKDTO item : list) {
                    IncidenciasPasosSPDTO ipasos = new IncidenciasPasosSPDTO();
                    ipasos.setIncidencia(new IncidenciasSPDTO());
                    ipasos.getIncidencia().setAbonado(dto);
                    ipasos.getIncidencia().setCliente(dto.getCliente());

                    ipasos.setEstado(new EstadosSPDTO(item.getCodEstado()));
                    ipasos.setTrabajo(new TrabajosSPDTO(item.getCodTrabajo()));
                    ipasos.setPrioridad(new PrioridadesSPDTO(item.getCodPrioridad()));
                    ipasos.setTipo(new TiposSPDTO(item.getCodTipo()));
                    ipasos.setResultadoFinal(new ResultadoFinalSPDTO(item.getCodResultado(), null));
                    if (!StringUtils.isBlank(item.getAsignaciones())) {
                        ipasos.setAsignaciones(new ArrayList<>());
                        for (String s : StringUtils.split(item.getAsignaciones(), ",")) {
                            try {
                                ipasos.getAsignaciones().add(asignacionesSPBusiness.findById(new AsignacionesSPDTO(Long.parseLong(s))));
                            } catch (Exception e) {
                                // No hacemos nada
                            }
                        }
                    }
                    logger.info("Creando incidencia");
                    ipasos.setEnvioNotificacion(new EnvioNotificacionInicidenciaDTO(true));
                    incidenciasPasosSPBusiness.create(ipasos);
                    logger.info("Incidneica creada");
                }
            }
        }
    }

    public void setPaqueteIncidenciaMKBusiness(IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness) {
        this.paqueteIncidenciaMKBusiness = paqueteIncidenciaMKBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }
}
