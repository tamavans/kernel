package es.gossan.kernel.security.dto;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.common.utils.security.GosPermisosEnum;

public final class GosUserDTO extends User implements Serializable {

    private static final long serialVersionUID = 214760282550356411L;

    /**
     * Nombre y apellidos del usuario.
     */
    private String personalName;

    /**
     * DataSource al que se conecta el usuario.
     */
    private ConnectionProfileEnum connectionProfile;
    private List<DomainDTO> dominios;
    /**
     * Durante el proceso de autenticación Spring establece a null la propiedad password, por tanto, utilizamos la propiedad digestPasswd, que
     * contiene la contraseña encriptada, para poder hacer verificaciones.
     */
    private String digestPasswd;
    private Map<Long, DomainDTO> dominiosMap;
    private Date lastPasswordResetDate;

    /**
     * Indica si la autenticación del usuario se realiza desde AAD.
     */
    private boolean authAzureActiveDirectory = false;

    /**
     * Indica si es usuario de sistemas.
     */
    private boolean systemUser;

    public GosUserDTO(String username, //
            String password, //
            Collection<? extends GrantedAuthority> authorities) {

        super(username, password, //
                true, //
                true, //
                true, //
                true, //
                authorities);
    }

    public GosUserDTO(String username, //
            String password, //
            boolean enabled, //
            boolean accountNonExpired, //
            boolean credentialsNonExpired, //
            boolean accountNonLocked, //
            Collection<? extends GrantedAuthority> authorities, //
            ConnectionProfileEnum connectionProfile, //
            String personalName) {

        super(username, //
                password, //
                enabled, //
                accountNonExpired, //
                credentialsNonExpired, //
                accountNonLocked, //
                authorities);

        this.connectionProfile = connectionProfile;
        this.personalName = personalName;
    }

    public ConnectionProfileEnum getConnectionProfile() {
        return connectionProfile;
    }

    public String getPersonalName() {
        return personalName;
    }

    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    public List<DomainDTO> getDominios() {
        return dominios;
    }

    public void setDominios(List<DomainDTO> dominios) {
        this.dominios = dominios;

        if (dominios != null && !dominios.isEmpty()) {

            dominiosMap = new HashMap<>();

            for (DomainDTO d : dominios) {
                dominiosMap.put(d.getId(), d);
            }
        } else {
            dominiosMap = null;
        }
    }

    public Map<Long, DomainDTO> getDominiosMap() {
        return dominiosMap;
    }

    public Date getLastPasswordResetDate() {
        return lastPasswordResetDate;
    }

    public void setLastPasswordResetDate(Date lastPasswordResetDate) {
        this.lastPasswordResetDate = lastPasswordResetDate;
    }

    public boolean isAuthAzureActiveDirectory() {
        return authAzureActiveDirectory;
    }

    public void setAuthAzureActiveDirectory(boolean authAzureActiveDirectory) {
        this.authAzureActiveDirectory = authAzureActiveDirectory;
    }

    public boolean isSystemUser() {
        return systemUser;
    }

    public void setSystemUser(boolean systemUser) {
        this.systemUser = systemUser;
    }

    public String getDigestPasswd() {
        return digestPasswd;
    }

    public void setDigestPasswd(String digestPasswd) {
        this.digestPasswd = digestPasswd;
    }

    public static GosUserDTO createFakeFullAuthorities(ConnectionProfileEnum sessionProfile) {
        StringBuilder sbuild = new StringBuilder();

        for (GosPermisosEnum p : GosPermisosEnum.values()) {
            sbuild.append(",").append(p.name());
        }

        return createFake(sessionProfile, AuthorityUtils.commaSeparatedStringToAuthorityList(sbuild.toString().substring(1)));
    }

    public static GosUserDTO createFakeNoAuthorities(ConnectionProfileEnum sessionProfile) {
        return createFake(sessionProfile, AuthorityUtils.NO_AUTHORITIES);
    }

    public static GosUserDTO createFake(ConnectionProfileEnum sessionProfile, Collection<? extends GrantedAuthority> authorities) {
        return new GosUserDTO("system", "", true, false, true, false, authorities, sessionProfile, "system");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()).append(": ");
        sb.append("Username: ").append(getUsername()).append("; ");
        sb.append("Password: [PROTECTED]; ");
        sb.append("Enabled: ").append(isEnabled()).append("; ");
        sb.append("AccountNonExpired: ").append(this.isAccountNonExpired()).append("; ");
        sb.append("CredentialsNonExpired: ").append(this.isCredentialsNonExpired()).append("; ");
        sb.append("AccountNonLocked: ").append(this.isAccountNonLocked()).append("; ");
        sb.append("ConnectionProfile: ").append(connectionProfile).append("; ");
        sb.append("LastPasswordResetDate: ").append(lastPasswordResetDate).append("; ");
        sb.append("AuthAzureActiveDirectory: ").append(authAzureActiveDirectory).append("; ");
        sb.append("SystemUser: ").append(systemUser).append("; ");

        if (dominios == null) {
            sb.append("Dominios: ").append(dominios).append("; ");
        } else {
            sb.append("Dominios: [");

            boolean first = true;
            for (DomainDTO dominio : dominios) {
                if (!first) {
                    sb.append(",");
                }
                first = false;

                sb.append(dominio.getName());
            }

            sb.append("]; ");
        }

        if (getAuthorities() == null) {
            sb.append("Authorities: ").append(getAuthorities()).append("; ");
        } else {
            sb.append("Authorities: [");

            boolean first = true;
            for (GrantedAuthority auth : getAuthorities()) {
                if (!first) {
                    sb.append(",");
                }
                first = false;

                sb.append(auth);
            }

            sb.append("]; ");
        }

        return sb.toString();
    }
}
