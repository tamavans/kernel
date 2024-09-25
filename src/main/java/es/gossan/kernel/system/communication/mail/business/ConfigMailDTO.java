package es.gossan.kernel.system.communication.mail.business;

import java.util.Map;
import java.util.Properties;

public class ConfigMailDTO {
    private Map<String, String> config;
    private Properties properties;

    public Map<String, String> getConfig() {
        return config;
    }

    public void setConfig(Map<String, String> config) {
        this.config = config;
    }

    public Properties getProperties() {
        return properties;
    }

    public void setProperties(Properties properties) {
        this.properties = properties;
    }
}
