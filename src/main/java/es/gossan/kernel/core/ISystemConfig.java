package es.gossan.kernel.core;

import javax.annotation.Nullable;

public interface ISystemConfig {

    /**
     * Dada una clave devuelve el valor asociado.
     */
    @Nullable
    String value(@Nullable String key);
}
