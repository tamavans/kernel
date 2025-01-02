package es.gossan.kernel.clients.parlem.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;

public class ParlemPimServiciosPRDTO extends BasicDTO {

    private static final long serialVersionUID = -7083975220391625479L;

    String codPim;
    Long codServicio;
    Double impServicio;
    Long codServicioPromo;
    Double impServicioPromo;
    Integer numMesesPromo;
    Integer indMontoPorcentajePromo;
    Date fecDesde;
    Date fecHasta;

    public String getCodPim() {
        return codPim;
    }

    public void setCodPim(String codPim) {
        this.codPim = codPim;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public Double getImpServicio() {
        return impServicio;
    }

    public void setImpServicio(Double impServicio) {
        this.impServicio = impServicio;
    }

    public Long getCodServicioPromo() {
        return codServicioPromo;
    }

    public void setCodServicioPromo(Long codServicioPromo) {
        this.codServicioPromo = codServicioPromo;
    }

    public Double getImpServicioPromo() {
        return impServicioPromo;
    }

    public void setImpServicioPromo(Double impServicioPromo) {
        this.impServicioPromo = impServicioPromo;
    }

    public Integer getNumMesesPromo() {
        return numMesesPromo;
    }

    public void setNumMesesPromo(Integer numMesesPromo) {
        this.numMesesPromo = numMesesPromo;
    }

    public Integer getIndMontoPorcentajePromo() {
        return indMontoPorcentajePromo;
    }

    public void setIndMontoPorcentajePromo(Integer indMontoPorcentajePromo) {
        this.indMontoPorcentajePromo = indMontoPorcentajePromo;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
}
