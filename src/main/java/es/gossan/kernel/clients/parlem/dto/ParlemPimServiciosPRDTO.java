package es.gossan.kernel.clients.parlem.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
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

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
}
