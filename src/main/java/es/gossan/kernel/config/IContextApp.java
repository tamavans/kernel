package es.gossan.kernel.config;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.security.dto.GosUserDTO;

public interface IContextApp {

    ConnectionProfileEnum getProfile();

    Map<String, Object> userInfo();

    String getRequestLocale();

    /**
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     */
    GosUserDTO getUser();

    Optional<DomainDTO> getDomain();

    /**
     * @return Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     */
    Authentication getUserAuthenticated();

    /**
     * @return Devuelve {@code true} si el perfil de conexión esta activo y existe los bean para la conexión, en caso contrario {@code false}.
     */
    boolean isValidConnectionProfile();

    /**
     * Obtiene un bean a partir de su nombre y tipo.
     */
    <T> T getBean(String name, Class<T> requiredType) throws BusinessException;

    /**
     * Obtiene un bean a partir de su tipo.
     */
    <T> T getBean(Class<T> requiredType) throws BusinessException;

    /**
     * Obtiene un bean a partir de su nombre.
     */
    Object getBean(String name) throws BusinessException;

    void clearSecurityContext();

    /**
     * @return Devuelve {@code true} si el perfil de conexión esta activo, en caso contrario {@code false}.
     */
    boolean isActiveConnectionProfile(ConnectionProfileEnum connectionProfile);

    /**
     * Método para almacenar información en el contexto de la aplicación
     */
    void setAttribute(String key, Object value);

    /**
     * Método para obtener información del contexto de la aplicación
     */
    Object getAttribute(String key);

}
