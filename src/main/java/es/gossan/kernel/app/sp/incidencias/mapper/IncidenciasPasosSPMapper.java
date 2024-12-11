package es.gossan.kernel.app.sp.incidencias.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IncidenciasPasosSPMapper extends BaseMapperInterface<IncidenciasPasosSPDTO> {

    void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * avanza la incidencia e informa un codigo de trabajo.
     */
    void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obitne los datos para calendario de asignacion de citas.
     */
    List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * devuelve los objeto de tipo incidenciaspasos para generar las comunicaciones de los adeudos.
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * Busqueda específica para la pantalla HOME
     */
    List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obtiene el codigo máximo de secuencia dada una incidencia.
     * 
     * @param dto
     *            será obligatorio informar el codigo de secuencia
     */
    Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obtiener la fecha y el usuario de creación de la incidencia.
     */
    IncidenciasPasosSPDTO obtenerFechaUsuarioCreacion(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    ClienteCCDTO obtenerCliente(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    AbonadosCCDTO obtenerAbonado(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * devuelve el número de incidicencias abiertas desde una fecha determinada, sobre un cliente y de los tipos indicados. Lo usaremos para detectar
     * incicencias de impagos.
     */
    Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    IncidenciasPasosSPDTO getHeavyTextField(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    Long erasable(IncidenciasPasosSPDTO criteria) throws GossanMapperException, SQLException;

    Date maxFecIntroduccion() throws GossanMapperException, SQLException;

    Date minFecIntroduccion() throws GossanMapperException, SQLException;
}
