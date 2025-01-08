package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;

public class RequestDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 4284506435204163577L;

    /**
     * Tipo de petición invocada.
     */
    String request;

    /**
     * Usuario de Lleida.net.
     */
    String user;

    /**
     * Contraseña del usuario.
     */
    String password;

    public RequestDTO() {

    }

    public final String getRequest() {
        return request;
    }

    public final void setRequest(String request) {
        this.request = request;
    }

    public final String getUser() {
        return user;
    }

    public final void setUser(String user) {
        this.user = user;
    }

    public final String getPassword() {
        return password;
    }

    public final void setPassword(String password) {
        this.password = password;
    }

}
