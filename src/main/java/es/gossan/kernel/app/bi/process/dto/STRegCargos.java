package es.gossan.kernel.app.bi.process.dto;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.utils.formatters.GosFormatter;

public class STRegCargos {

    private Long codCocepto;
    private Double numUnidades;
    private Double importe;
    private Long codConceptoDTO;
    private Double numDescuento;
    private Integer tipDescuento;
    private String descripcion;
    private Date fecValor;

    public STRegCargos(//
            Long codCocepto, //
            Double numUnidades, //
            Double importe, //
            Long codConceptoDTO, //
            Double numDescuento, //
            Integer tipDescuento, //
            String descripcion, //
            Date fecValor) {

        this.codCocepto = codCocepto;
        this.numUnidades = numUnidades;
        this.importe = importe;
        this.codConceptoDTO = codConceptoDTO;
        this.numDescuento = numDescuento;
        this.tipDescuento = tipDescuento;
        this.descripcion = descripcion;
        this.fecValor = fecValor;
    }

    public Long getCodCocepto() {
        return codCocepto;
    }

    public void setCodCocepto(Long codCocepto) {
        this.codCocepto = codCocepto;
    }

    public Double getNumUnidades() {
        return numUnidades;
    }

    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    public Double getImporte() {
        return importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

    public Long getCodConceptoDTO() {
        return codConceptoDTO;
    }

    public void setCodConceptoDTO(Long codConceptoDTO) {
        this.codConceptoDTO = codConceptoDTO;
    }

    public Double getNumDescuento() {
        return numDescuento;
    }

    public void setNumDescuento(Double numDescuento) {
        this.numDescuento = numDescuento;
    }

    public Integer getTipDescuento() {
        return tipDescuento;
    }

    public void setTipDescuento(Integer tipDescuento) {
        this.tipDescuento = tipDescuento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Date getFecValor() {
        return fecValor;
    }

    public void setFecValor(Date fecValor) {
        this.fecValor = fecValor;
    }

    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.INVOICE);
        DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FINE_FORMATO);
        StringBuilder sbuild = new StringBuilder();

        sbuild.append("|C|").append(codCocepto != null //
                ? codCocepto.toString() //
                : "");
        sbuild.append("|U|").append(numUnidades != null //
                ? numUnidades.toString() //
                : "");
        sbuild.append("|I|").append(importe != null //
                ? df.format(importe)
                : "0");
        sbuild.append("|D|").append(codConceptoDTO != null //
                ? codConceptoDTO.toString() //
                : "");
        sbuild.append("|K|").append(numDescuento != null //
                ? numDescuento.toString()//
                : "");
        sbuild.append("|T|").append(tipDescuento != null//
                ? tipDescuento.toString()//
                : "");
        sbuild.append("|L|").append(StringUtils.isNotBlank(descripcion) //
                ? StringUtils.trim(descripcion) //
                : "");
        sbuild.append("|F|").append(fecValor != null //
                ? sdf.format(fecValor) //
                : "");
        sbuild.append("###");

        return sbuild.toString();
    }

}
