package es.gossan.kernel.system.util;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Clase que permite ejecutar funciones de forma segura en un contexto de sincronización, asegurando que solo una hebra pueda operar en un recurso
 * específico a la vez.
 *
 * @param <D>
 *            Tipo de dato que representa la clave de referencia.
 * @param <T>
 *            Tipo de dato que se pasa a la función a ejecutar.
 * @param <R>
 *            Tipo de dato que representa el resultado de la función.
 */
public class FSync<D, T, R> extends Sync<D> {

    /**
     * Ejecuta una función de forma sincronizada sobre un dato específico.
     *
     * @param data
     *            Dato sobre el que se va a ejecutar la función.
     * @param t
     *            Argumento que se pasará a la función.
     * @param f
     *            Función a ejecutar, que puede lanzar excepciones.
     * @return El resultado de la función ejecutada.
     * @throws RuleException
     *             Excepción relacionada con las reglas de negocio.
     * @throws BusinessException
     *             Excepción relacionada con errores de negocio.
     * @throws ApiException
     *             Excepción relacionada con problemas de API.
     */
    public R execute(D data, T t, FunctionSync<T, R> f) throws RuleException, BusinessException, ApiException {
        synchronized (getReference(data)) {
            try {
                return f.apply(t);
            } finally {
                removeReference(data);
            }
        }
    }
}
