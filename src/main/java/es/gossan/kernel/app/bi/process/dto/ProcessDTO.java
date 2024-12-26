package es.gossan.kernel.app.bi.process.dto;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;

public class ProcessDTO {

    private Long codCliente;
    private Long codClienteP;
    private Long codPeriodo;
    private Long codCiclo;
    private Date fecDesde;
    private Date fecHasta;
    private Integer indAlta;
    private Integer indActuacion;
    private Long indFormaPago;
    private String txtNumFormatoPago;
    private String txtIndFiscal;
    private String txtNombre;
    private String txtApellido;
    private String txtLastApellido;
    private String txtCalle;
    private String codPostal;
    private Long codProvincia;
    private Long codLocalidad;
    private Long codPais;
    private Long codCatImpositiva;
    private Long indImpresion;
    private Boolean facturable;
    private String numDiasVenc;
    private Long codAgrupacion;
    private Long codCatCliente;
    private Long codGrpImpresion;
    private Long codTipCliente;
    private TipoDocumentoEnum tipDocum;
    private Long numEjecucion;
    private Date fecEmision;
    private Date fecVencimiento;
    private Long numFactInternoAbonar;
    private Boolean simulacion;
    private String numFactura;
    private String username;
    private Long codNumSerie;

    private List<STRegCargos> cargos;

    public ProcessDTO() {
        // No hacemos nada
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public Long getCodClienteP() {
        return codClienteP;
    }

    public void setCodClienteP(Long codClienteP) {
        this.codClienteP = codClienteP;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public Long getCodCiclo() {
        return codCiclo;
    }

    public void setCodCiclo(Long codCiclo) {
        this.codCiclo = codCiclo;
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

    public Integer getIndAlta() {
        return indAlta;
    }

    public void setIndAlta(Integer indAlta) {
        this.indAlta = indAlta;
    }

    public Integer getIndActuacion() {
        return indActuacion;
    }

    public void setIndActuacion(Integer indActuacion) {
        this.indActuacion = indActuacion;
    }

    public Long getIndFormaPago() {
        return indFormaPago;
    }

    public void setIndFormaPago(Long indFormaPago) {
        this.indFormaPago = indFormaPago;
    }

    public String getTxtNumFormatoPago() {
        return txtNumFormatoPago;
    }

    public void setTxtNumFormatoPago(String txtNumFormatoPago) {
        this.txtNumFormatoPago = txtNumFormatoPago;
    }

    public String getTxtIndFiscal() {
        return txtIndFiscal;
    }

    public void setTxtIndFiscal(String txtIndFiscal) {
        this.txtIndFiscal = txtIndFiscal;
    }

    public String getTxtNombre() {
        return txtNombre;
    }

    public void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    public String getTxtApellido() {
        return txtApellido;
    }

    public void setTxtApellido(String txtApellido) {
        this.txtApellido = txtApellido;
    }

    public String getTxtLastApellido() {
        return txtLastApellido;
    }

    public void setTxtLastApellido(String txtLastApellido) {
        this.txtLastApellido = txtLastApellido;
    }

    public String getTxtCalle() {
        return txtCalle;
    }

    public void setTxtCalle(String txtCalle) {
        this.txtCalle = txtCalle;
    }

    public String getCodPostal() {
        return codPostal;
    }

    public void setCodPostal(String codPostal) {
        this.codPostal = codPostal;
    }

    public Long getCodProvincia() {
        return codProvincia;
    }

    public void setCodProvincia(Long codProvincia) {
        this.codProvincia = codProvincia;
    }

    public Long getCodLocalidad() {
        return codLocalidad;
    }

    public void setCodLocalidad(Long codLocalidad) {
        this.codLocalidad = codLocalidad;
    }

    public Long getCodPais() {
        return codPais;
    }

    public void setCodPais(Long codPais) {
        this.codPais = codPais;
    }

    public Long getCodCatImpositiva() {
        return codCatImpositiva;
    }

    public void setCodCatImpositiva(Long codCatImpositiva) {
        this.codCatImpositiva = codCatImpositiva;
    }

    public Long getIndImpresion() {
        return indImpresion;
    }

    public void setIndImpresion(Long indImpresion) {
        this.indImpresion = indImpresion;
    }

    public Boolean getFacturable() {
        return facturable;
    }

    public void setFacturable(Boolean facturable) {
        this.facturable = facturable;
    }

    public String getNumDiasVenc() {
        return numDiasVenc;
    }

    public void setNumDiasVenc(String numDiasVenc) {
        this.numDiasVenc = numDiasVenc;
    }

    public Long getCodAgrupacion() {
        return codAgrupacion;
    }

    public void setCodAgrupacion(Long codAgrupacion) {
        this.codAgrupacion = codAgrupacion;
    }

    public Long getCodCatCliente() {
        return codCatCliente;
    }

    public void setCodCatCliente(Long codCatCliente) {
        this.codCatCliente = codCatCliente;
    }

    public Long getCodGrpImpresion() {
        return codGrpImpresion;
    }

    public void setCodGrpImpresion(Long codGrpImpresion) {
        this.codGrpImpresion = codGrpImpresion;
    }

    public Long getCodTipCliente() {
        return codTipCliente;
    }

    public void setCodTipCliente(Long codTipCliente) {
        this.codTipCliente = codTipCliente;
    }

    public TipoDocumentoEnum getTipDocum() {
        return tipDocum;
    }

    public void setTipDocum(TipoDocumentoEnum tipDocum) {
        this.tipDocum = tipDocum;
    }

    public Long getNumEjecucion() {
        return numEjecucion;
    }

    public void setNumEjecucion(Long numEjecucion) {
        this.numEjecucion = numEjecucion;
    }

    public Date getFecEmision() {
        return fecEmision;
    }

    public void setFecEmision(Date fecEmision) {
        this.fecEmision = fecEmision;
    }

    public Date getFecVencimiento() {
        return fecVencimiento;
    }

    public void setFecVencimiento(Date fecVencimiento) {
        this.fecVencimiento = fecVencimiento;
    }

    public Long getNumFactInternoAbonar() {
        return numFactInternoAbonar;
    }

    public void setNumFactInternoAbonar(Long numFactInternoAbonar) {
        this.numFactInternoAbonar = numFactInternoAbonar;
    }

    public Boolean getSimulacion() {
        return simulacion;
    }

    public void setSimulacion(Boolean simulacion) {
        this.simulacion = simulacion;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getCodNumSerie() {
        return codNumSerie;
    }

    public void setCodNumSerie(Long codNumSerie) {
        this.codNumSerie = codNumSerie;
    }

    public List<STRegCargos> getCargos() {
        return cargos;
    }

    public void setCargos(List<STRegCargos> cargos) {
        this.cargos = cargos;
    }

}
