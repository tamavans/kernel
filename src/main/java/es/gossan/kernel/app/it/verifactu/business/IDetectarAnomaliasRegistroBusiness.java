package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IDetectarAnomaliasRegistroBusiness<E extends BasicDTO> {

    /**
     * L1E-01 Integridad-huella.<br>
     * <br>
     * Verifica que la propiedad 'huella' del registro a verificar sea igual a la huella calculada a partir de los datos del registro.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si la propiedad 'huella' del registro a verificar es igual a la huella calculada.<br>
     *         {@code false} en caso contrario.
     */
    boolean integridadHuella(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * L1E-02 Integridad-firma.<br>
     * <br>
     * Verifica si la propiedad 'firma' del registro a verificar es válida.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si la propiedad 'firma' del registro a verificar es válida.<br>
     *         {@code false} en caso contrario.
     */
    boolean integridadFirma(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * L1E-04 Trazabilidad-cadena-registro - Registro no es el primero, pero el registro anterior no está anotado o no existe.<br>
     * <br>
     * Verifica la propiedad 'registro anterior' del registro a verificar teniendo en cuenta que:<br>
     * - Si el registro a verificar es el primero, la propiedad debe estar vacía.<br>
     * - Si el registro a verificar no es el primero, la propiedad no debe estar vacía y el registro anterior debe existir.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el primero.<br>
     *         {@code true} si la propiedad 'registro anterior' no está vacía y el registro anterior existe.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadCadenaRegistroFaltanteRegistroAnterior(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * L1E-05 Trazabilidad-cadena-registro - Registro no es el último, pero el registro posterior no está anotado o no existe.<br>
     * <br>
     * Verifica la propiedad 'registro siguiente' del registro a verificar teniendo en cuenta que:<br>
     * - Si el registro a verificar es el último, la propiedad debe estar vacía.<br>
     * - Si el registro a verificar no es el último, la propiedad no debe estar vacía y el registro siguiente debe existir.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el último.<br>
     *         {@code true} si la propiedad 'registro siguiente' no está vacía y el registro siguiente existe.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadCadenaRegistroFaltanteRegistroSiguiente(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * L1E-07 Trazabilidad-cadena-huella - La huella del registro no se corresponde con la 'huella del registro anterior' almacenada en el registro
     * posterior.<br>
     * <br>
     * Verifica la propiedad 'huella del registro anterior' en el registro posterior teniendo en cuenta que:<br>
     * - Si el registro a verificar es el último, no es posible realizar la verificación.<br>
     * - Si el registro a verificar no es el último, la propiedad no debe estar vacía y debe corresponder con la huella del registro actual.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el último.<br>
     *         {@code true} si la propiedad 'huella del registro anterior' en el registro posterior no está vacía y corresponde con la huella del
     *         registro.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * L1E-08 Trazabilidad-cadena-huella - El campo 'huella del registro anterior' no se corresponde con la huella del registro anterior.<br>
     * <br>
     * Verifica la propiedad 'huella del registro anterior' del registro a verificar teniendo en cuenta que:<br>
     * - Si el registro a verificar es el primero, la propiedad debe estar vacía.<br>
     * - Si el registro a verificar no es el primero, la propiedad no debe estar vacía y debe corresponder con la huella del registro anterior.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el primero.<br>
     *         {@code true} si la propiedad 'huella del registro anterior' no está vacía y corresponde con la huella del registro anterior.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadCadenaHuellaNoCoincideRegistroAnterior(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * LIE-11 Trazabilidad-fechas - Fecha-hora anterior a la fecha del reg. anterior.<br>
     * <br>
     * Verifica la propiedad 'FechaHoraHusoGenRegistro' del registro a verificar teniendo en cuenta que:<br>
     * - Si el registro a verificar es el primero, no es posible realizar la verificación.<br>
     * - Si el registro a verificar no es el primero, la propiedad debe ser mayor o igual que la misma propiedad del registro anterior.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el primer registro.<br>
     *         {@code true} si la propiedad 'FechaHoraHusoGenRegistro' del regisro a verificar tiene un valor mayor o igual que la misma propiedad del
     *         registro anterior.<br>
     *         {@code false} en caso contario.
     */
    boolean trazabilidadFechasRegistroAnterior(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * LIE-12 Trazabilidad-fechas - Fecha-hora posterior a la fecha del registro posterior.<br>
     * <br>
     * Verifica la propiedad 'FechaHoraHusoGenRegistro' del registro a verificar teniendo en cuenta que:<br>
     * - Si el registro a verificar es el último, no es posible realizar la verificación.<br>
     * - Si el registro a verificar no es el último, la propiedad debe ser menor o igual que la misma propiedad del registro posterior.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si el registro a verificar es el último registro.<br>
     *         {@code true} si la propiedad 'FechaHoraHusoGenRegistro' del registro a verificar tiene un valor menor o igual que la misma propiedad
     *         del registro posterior.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadFechasRegistroSiguiente(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * LIE-13 Trazabilidad-fechas - Registro con fecha-hora de generación posterior a la fecha-hora actual del sistema.<br>
     * <br>
     * Verifica que la propiedad 'FechaHoraHusoGenRegistro' no sea posterior a la hora actual del sistema.
     * 
     * @param registro
     *            Registro a verificar.
     * @return {@code true} si la propiedad 'FechaHoraHusoGenRegistro' no es posterior a la hora actual del sistema.<br>
     *         {@code false} en caso contrario.
     */
    boolean trazabilidadFechasFutura(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * Valida un registro.
     * 
     * @param registro
     *            Registro a verificar.
     * @return Lista con las anomalias detectadas o lista vacía si no exiten anomalías.
     */
    List<TipoAnomaliaEnum> verificar(E dto) throws BusinessException, RuleException, ApiException;

}
