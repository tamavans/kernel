package es.gossan.kernel.app.bi.process.dto;

import org.apache.commons.lang3.StringUtils;

public class STRegCargos {

    private String codCocepto;
    private String numUnidades;
    private String impCargo;
    private String codConceptoDTO;
    private String numDescuento;
    private String tipDescuento;
    private String txtConcepto;
    private String fecValorReg;

    public STRegCargos(String codCocepto, String numUnidades, String impCargo, String codConceptoDTO, String numDescuento, String tipDescuento,
            String txtConcepto, String fecValorReg) {
        this.codCocepto = codCocepto;
        this.numUnidades = numUnidades;
        this.impCargo = impCargo;
        this.codConceptoDTO = codConceptoDTO;
        this.numDescuento = numDescuento;
        this.tipDescuento = tipDescuento;
        this.txtConcepto = txtConcepto;
        this.fecValorReg = fecValorReg;
    }

    /**
     * @return the codCocepto
     */
    public String getCodCocepto() {
        return codCocepto;
    }

    /**
     * @param codCocepto
     *            the codCocepto to set
     */
    public void setCodCocepto(String codCocepto) {
        this.codCocepto = codCocepto;
    }

    /**
     * @return the numUnidades
     */
    public String getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(String numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the impCargo
     */
    public String getImpCargo() {
        return impCargo;
    }

    /**
     * @param impCargo
     *            the impCargo to set
     */
    public void setImpCargo(String impCargo) {
        this.impCargo = impCargo;
    }

    /**
     * @return the codConceptoDTO
     */
    public String getCodConceptoDTO() {
        return codConceptoDTO;
    }

    /**
     * @param codConceptoDTO
     *            the codConceptoDTO to set
     */
    public void setCodConceptoDTO(String codConceptoDTO) {
        this.codConceptoDTO = codConceptoDTO;
    }

    /**
     * @return the numDescuento
     */
    public String getNumDescuento() {
        return numDescuento;
    }

    /**
     * @param numDescuento
     *            the numDescuento to set
     */
    public void setNumDescuento(String numDescuento) {
        this.numDescuento = numDescuento;
    }

    /**
     * @return the tipDescuento
     */
    public String getTipDescuento() {
        return tipDescuento;
    }

    /**
     * @param tipDescuento
     *            the tipDescuento to set
     */
    public void setTipDescuento(String tipDescuento) {
        this.tipDescuento = tipDescuento;
    }

    /**
     * @return the txtConcepto
     */
    public String getTxtConcepto() {
        return txtConcepto;
    }

    /**
     * @param txtConcepto
     *            the txtConcepto to set
     */
    public void setTxtConcepto(String txtConcepto) {
        this.txtConcepto = txtConcepto;
    }

    /**
     * @return the fecValorReg
     */
    public String getFecValorReg() {
        return fecValorReg;
    }

    /**
     * @param fecValorReg
     *            the fecValorReg to set
     */
    public void setFecValorReg(String fecValorReg) {
        this.fecValorReg = fecValorReg;
    }

    /*
     * (non-Javadoc)
     * 
     * @see java.lang.Object#toString()
     */
    public String toString() {
        StringBuilder sbuild = new StringBuilder();

        sbuild.append("|C|").append(codCocepto);
        sbuild.append("|U|").append(numUnidades);
        sbuild.append("|I|").append(impCargo);
        sbuild.append("|D|").append(codConceptoDTO);
        sbuild.append("|K|").append(numDescuento);
        sbuild.append("|T|").append(tipDescuento);
        sbuild.append("|L|").append(StringUtils.trim(txtConcepto));
        sbuild.append("|F|").append(fecValorReg);
        sbuild.append("###");

        return sbuild.toString();
    }

}
