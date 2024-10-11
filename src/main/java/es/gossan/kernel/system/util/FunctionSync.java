package es.gossan.kernel.system.util;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Interfaz funcional que representa una operación que toma un argumento y devuelve un resultado, permitiendo lanzar excepciones específicas.
 *
 * @param <T>
 *            Tipo de dato del argumento de entrada.
 * @param <R>
 *            Tipo de dato del resultado de salida.
 */
@FunctionalInterface
public interface FunctionSync<T, R> {
    /**
     * Aplica la función al argumento dado.
     *
     * @param t
     *            Argumento de entrada.
     * @return Resultado de la operación.
     * @throws BusinessException
     *             Excepción relacionada con errores de negocio.
     * @throws RuleException
     *             Excepción relacionada con las reglas de negocio.
     * @throws ApiException
     *             Excepción relacionada con problemas de API.
     */
    R apply(T t) throws BusinessException, RuleException, ApiException;
}
