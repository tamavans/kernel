package es.gossan.kernel.core.utils;

public interface IUtilsMessages {

    public String getMessage(String key);

    public String getMessage(String key, Object... params);

    public String getMessageLocale(String locale, String key, Object... params);

    public String getError(String key, Object... params);

}
