package es.gossan.kernel.error.management;

import org.springframework.lang.Nullable;

public interface IClassErrorEnum {

    /**
     * @return Mensaje asociado al error o null.
     */
    @Nullable
    String getMessage();

    /**
     * @return Código asociado al error.
     */
    String getCode();

    /**
     * @return Etiqueta del idioma asociada al error o null.
     */
    @Nullable
    String getLanguageTag();

}
