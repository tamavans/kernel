package es.gossan.kernel.security;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.security.dto.GosUserDTO;

@Component
public class GosSecurity {

    private IContextApp contextApp;

    @Autowired
    public GosSecurity(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public boolean tienePermiso(GosPermisosEnum permiso) {
        return tienePermiso(permiso.name());
    }

    public boolean tienePermiso(String permiso) {
        boolean valido = false;
        if (!StringUtils.isBlank(permiso)) {
            Authentication userAuthen = contextApp.getUserAuthenticated();
            // esto afecta a los test de clientes
            if (userAuthen != null && userAuthen.getAuthorities() != null && !userAuthen.getAuthorities().isEmpty()) {
                for (GrantedAuthority item : userAuthen.getAuthorities()) {
                    if (StringUtils.equalsIgnoreCase(item.getAuthority(), permiso)) {
                        valido = true;
                        break;
                    }
                }
            }
        }
        return valido;
    }

    public boolean estaEnElDominio(Long dominio) {
        if (dominio != null) {
            GosUserDTO user = contextApp.getUser();
            for (DomainDTO d : user.getDominios()) {
                if (d.getId().equals(dominio)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Devuelve true si el usuario tiene al menos uno de los permisos indicados
     * 
     * @param permissions
     * @return
     */
    public boolean areAnyGranted(GosPermisosEnum... permissions) {
        for (GosPermisosEnum permission : permissions) {
            if (tienePermiso(permission.name())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Devuelve true si el usuario tiene todos los permisos indicados
     * 
     * @param permissions
     * @return
     */
    public boolean areAllGranted(GosPermisosEnum... permissions) {
        for (GosPermisosEnum permission : permissions) {
            if (!tienePermiso(permission.name())) {
                return false;
            }
        }

        return true;
    }

    /**
     * @deprecated Inject ContextApp in class that use this
     */
    @Deprecated(forRemoval = true, since = "2024-07-30")
    public IContextApp getContextApp() {
        return contextApp;
    }
}
