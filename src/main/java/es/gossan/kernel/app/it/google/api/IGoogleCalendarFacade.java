package es.gossan.kernel.app.it.google.api;

import java.io.Serializable;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

public interface IGoogleCalendarFacade extends Serializable {

    void addEvent(IncidenciasPasosSPDTO dto);

    void removeEvent(IncidenciasPasosSPDTO dto);
}
