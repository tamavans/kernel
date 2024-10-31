package es.gossan.kernel.core.utils;

import java.util.Date;

public class RangoFechas {
    private final Date fDesde;
    private final Date fHasta;

    public RangoFechas(Date fDesde, Date fHasta) {
        this.fDesde = fDesde;
        this.fHasta = fHasta;
    }

    public boolean haySolapamiento(RangoFechas rangoFechas) {
        return !(fDesde.compareTo(rangoFechas.fDesde) < 0 && fHasta.compareTo(rangoFechas.fDesde) < 0
                || fDesde.compareTo(rangoFechas.fHasta) > 0 && fHasta.compareTo(rangoFechas.fHasta) > 0);
    }

    public Date getfDesde() {
        return fDesde;
    }

    public Date getfHasta() {
        return fHasta;
    }
}
