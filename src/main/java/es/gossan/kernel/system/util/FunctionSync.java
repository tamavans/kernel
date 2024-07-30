package es.gossan.kernel.system.util;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@FunctionalInterface
public interface FunctionSync<T, R> {
    R apply(T t) throws BusinessException, RuleException, ApiException;
}
