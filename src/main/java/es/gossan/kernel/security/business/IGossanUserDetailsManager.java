package es.gossan.kernel.security.business;

import java.io.Serializable;
import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.GroupManager;
import org.springframework.security.provisioning.UserDetailsManager;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.kernel.security.dto.GosUserDTO;

public interface IGossanUserDetailsManager extends UserDetailsManager, GroupManager, Serializable {

    GosUserDTO findUserByUserName(String username);

    void updateExtendsUser(GosUserDTO user);

    void crearDominio(DomainDTO domain);

    void actualizarDominio(DomainDTO domain);

    void eliminarDomino(DomainDTO d);

    List<DomainDTO> obtenerDominios();

    void anadirDominios(GosUserDTO usuario);

    void marcarDominioPorDefecto(DomainDTO d, GosUserDTO usuario);

    void eliminarDominoUsuario(DomainDTO d, GosUserDTO usuario);

    List<DomainDTO> dominiosDeUsuario(GosUserDTO user);

    /**
     * Busca a los usuarios que cumplen con las condiciones de filtrado. Si los valores son vacíos devuelven todos los registros.
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    List<UserNodeData> findUser(UserNodeData filtro);

    /**
     * Devuelve el listado de usuarios
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    List<GosUserDTO> findAllUserNames();

    /**
     * Devuelve el listado de autorizaciones disponibles en bbdd.
     * 
     * @return listado de autorizaciones.
     */
    List<String> findAllAuthorization();

    /**
     * Añade una autorización al usuario
     * 
     * @param username
     *            usuario objeto.
     * @param authority
     *            autorización.
     */
    void addAutorization(String username, String authority);

    /**
     * Borra una autorizacion del usuario indicado.
     * 
     * @param username
     *            usuario
     * @param authority
     *            autorización a borrar.
     */
    void removeUserFromAutorization(String username, String authority);

    /**
     * Actualiza nobmre y apellidos del usuario.
     * 
     * @param username
     *            usuario
     * @param name
     *            nombre y apellidos del usuario.
     */
    void updatePersonalNameFormUser(String username, String name);

    /**
     * Devuelve un registro por cada autorización de cada grupo.
     * 
     * @return listado de autorizacioens y grupos.
     */
    List<GroupDTO> findAllGroupsWithAuthorization();

    /**
     * Incrementa en uno el número de intentos fallidos de inicio de sesión del usuario.
     * 
     * @param username
     *            el nombre de usuario al que se le incrementarán los intentos fallidos
     */
    void incrementFailedAttempts(String username);

    /**
     * Restablece el contador de intentos fallidos de inicio de sesión a cero.
     * 
     * Debe llamarse tras un inicio de sesión exitoso.
     * 
     * @param username
     *            el nombre de usuario al que se le restablecerá el contador
     */
    void resetFailedAttempts(String username);

    /**
     * Recupera el número actual de intentos fallidos de inicio de sesión para el usuario.
     * 
     * @param username
     *            el nombre de usuario
     * @return el número de intentos fallidos registrados
     */
    int getFailedAttempts(String username);

    /**
     * Marca la cuenta del usuario como bloqueada.
     * 
     * El campo "account_non_locked" se debe establecer en "false". Este método puede registrar adicionalmente la hora de bloqueo si se requiere.
     * 
     * @param username
     *            el nombre de usuario a bloquear
     */
    void lockUser(String username);

    /**
     * Verifica si el usuario a puede ser modificado por el usuario b.
     */
    boolean checkIfUserCanBeEdited(GosUserDTO a, GosUserDTO b);

    /**
     * Verifica si la contraseña introducida es válida para el usuario autenticado.
     */
    boolean validatePasswordForAuthenticatedUser(String rawPassword);

    /**
     * @deprecated Se debe de eliminar cuando el sistema esté trabajando con BCrypt.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    void updateForEncodePassword(GosUserDTO user);

    /**
     * @deprecated Se debe de eliminar cuando el sistema esté trabajando con BCrypt.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    UserDetails loadUserByUsernameForEncodePassword(String username) throws UsernameNotFoundException;

}