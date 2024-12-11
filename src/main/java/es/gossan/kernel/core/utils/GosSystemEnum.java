package es.gossan.kernel.core.utils;

import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.kernel.core.ISystemConfig;

public enum GosSystemEnum implements ISystemConfig {
    instance;

    private Logger logger = LoggerFactory.getLogger(GosSystemEnum.class);

    private ResourceBundle gosSystemProperties = null;

    public static final String CLIENTE_ID = "goss.app.context.cliente.id";

    private GosSystemEnum() {
        // Aquí cargaría el archivo de configuración si fuese necesario, tal y como hace en gosbilling
    }

    @Override
    public String value(String key) {
        if (!StringUtils.isBlank(key)) {
            if (gosSystemProperties != null && gosSystemProperties.containsKey(key)) {
                return gosSystemProperties.getString(key);
            } else {
                if (gosSystemProperties == null)
                    logger.error("El sistema no ha podido iniciar el recurso.");
                else
                    logger.error("Propiedad del sistema no encontrada: {}.", key);
            }
        }
        return null;
    }
}
