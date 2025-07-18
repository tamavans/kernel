package es.gossan.kernel.app.sp.incidencias.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IIncidenciasPasosSPBusiness extends IBasicBusiness<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper> {

    /**
     * crear una incidencia identica a la facilitada por codIncidencia aumentando el codseq.
     */
    void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * Avanza la incidencia e inserta un registro actualizado en incidencias asignaciones.
     */
    void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * devuelve un listado de incidencias por tipo de trabajo.
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws BusinessException;

    Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws BusinessException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto, String preSubject) throws BusinessException, RuleException, ApiException;

    void loadExtraData(List<IncidenciasPasosSPDTO> list, int ini, int max) throws BusinessException;

    byte[] generarInforme(String informe, Long codIncidencia) throws BusinessException, RuleException, ApiException;

    Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> searchTech(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException, ApiException;

    Date maxFecIntroduccion() throws RuleException, BusinessException, ApiException;

    Date minFecIntroduccion() throws RuleException, BusinessException, ApiException;

    void firmarIncidencia(GestionDocumentalCCDTO gestionDocumental) throws RuleException, BusinessException, ApiException;

    void envioInformeNotificacion(IncidenciasPasosSPDTO dto)
            throws BusinessException, RuleException, ApiException, BusinessMailException, ApiMailException;
}