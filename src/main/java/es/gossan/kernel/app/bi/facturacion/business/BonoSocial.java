package es.gossan.kernel.app.bi.facturacion.business;

import java.util.Date;
import java.util.GregorianCalendar;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.kernel.core.utils.RangoFechas;

public class BonoSocial {

    private static final GregorianCalendar FECHA_HASTA_DEFECTO = new GregorianCalendar(2999, 0, 1);
    private final Double cantidad;
    private final RangoFechas rangoFechas;
    private final CodigoProcesoPagoEnum codigoProcesoPago;
    private final String numeroBono;
    private final String textoLegal;

    public BonoSocial(Double importeConfigurado, Date fechaDesdeConfigurada, Date fechaHastaConfigurada, CodigoProcesoPagoEnum codigoProcesoPago,
            String numeroBono, String textoLegal) {
        this.cantidad = importeConfigurado;
        if (fechaHastaConfigurada == null) {
            this.rangoFechas = new RangoFechas(fechaDesdeConfigurada, FECHA_HASTA_DEFECTO.getTime());
        } else {
            this.rangoFechas = new RangoFechas(fechaDesdeConfigurada, fechaHastaConfigurada);
        }
        this.codigoProcesoPago = codigoProcesoPago;
        this.numeroBono = numeroBono;
        this.textoLegal = textoLegal;
    }

    @JsonIgnore
    public boolean esAplicable(RangoFechas rangoFechasFactura) {
        return rangoFechas.getfDesde() != null && rangoFechas.haySolapamiento(rangoFechasFactura);
    }

    public Double calculaImporteSobreTotalAPagar(Double totalPagar) {
        if (totalPagar < cantidad) {
            return totalPagar;
        }
        return cantidad;
    }

    public Double getCantidad() {
        return cantidad;
    }

    public RangoFechas getRangoFechas() {
        return rangoFechas;
    }

    public CodigoProcesoPagoEnum getCodigoProcesoPago() {
        return codigoProcesoPago;
    }

    public String getDescripcion() {
        if (textoLegal.contains("%s")) {
            return String.format(textoLegal, numeroBono);
        }
        return textoLegal + " " + numeroBono;
    }

    public String getNumeroBono() {
        return numeroBono;
    }
}
