package es.gossan.kernel.versiones.dto;

import java.io.Serializable;
import java.util.Date;

public class VersionesDTO implements Serializable {

    private static final long serialVersionUID = 2293313475551156803L;

    private String version;
    private Date fecDesde;

    public VersionesDTO() {
    }

    public VersionesDTO(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }
}