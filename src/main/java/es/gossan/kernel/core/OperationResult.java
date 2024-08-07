package es.gossan.kernel.core;

import java.util.ArrayList;
import java.util.List;

import es.gossan.kernel.error.management.IClassErrorEnum;

/**
 * Una clase para encapsular el resultado de una operación junto con cualquier incidencia que pueda haber ocurrido.
 *
 * @param <T>
 *            el tipo del resultado de la operación
 */
public class OperationResult<T> {
    private T result;
    private List<IClassErrorEnum> incidents;

    /**
     * Construye un OperationResult con el resultado dado.
     *
     * @param result
     *            el resultado de la operación
     */
    public OperationResult(T result) {
        this.result = result;
        this.incidents = new ArrayList<>();
    }

    /**
     * Devuelve el resultado de la operación.
     *
     * @return el resultado de la operación
     */
    public T getResult() {
        return result;
    }

    /**
     * Agrega una incidencia a la lista de incidencias.
     *
     * @param incident
     *            la incidencia a agregar
     */
    public void addIncident(IClassErrorEnum incident) {
        this.incidents.add(incident);
    }

    /**
     * Devuelve la lista de incidencias.
     *
     * @return la lista de incidencias
     */
    public List<IClassErrorEnum> getIncidents() {
        return incidents;
    }

    /**
     * Verifica si hubo alguna incidencia.
     *
     * @return true si hubo alguna incidencia, false de lo contrario
     */
    public boolean hasIncidents() {
        return !incidents.isEmpty();
    }
}
