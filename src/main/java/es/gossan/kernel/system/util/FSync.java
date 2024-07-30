package es.gossan.kernel.system.util;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class FSync<D, T, R> extends Sync<D> {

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
