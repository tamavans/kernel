package es.gossan.kernel.excel.dto;

import es.gossan.kernel.excel.estilos.TipoEstilo;

public class CeldaExcelDTO {

    /**
     * Atributo valor de una celda.
     */
    private Object valor;
    /**
     * Atributo estilo de una celda.
     */
    private TipoEstilo estilo;
    /**
     * Atributo que indica si la celda contiene una fórmula.
     */
    private Boolean formula;
    /**
     * Atributo que indica el tamaño horizontal.
     */
    private Integer tamX;
    /**
     * Atributo que indica el tamaño vertical.
     */
    private Integer tamY;

    /**
     * Constructor por defecto, que incia todo a null
     */
    public CeldaExcelDTO() {
        this(null, null, null, null, null);
    }

    /**
     * Constructor para inicializar la celda como celda de datos teniendo en cuenta el tipo de estilo que va a tener la celda. Para estilo generico el
     * tipo de estilo se pasa como nulo.
     * 
     * @param valor
     *            de la celda
     * @param tipo
     *            tipo
     */
    public CeldaExcelDTO(Object valor, TipoEstilo tipo) {
        this(valor, tipo, false, 1, 1);
    }

    /**
     * Constructor para inicializar la celda como la cabecera del excel.
     * 
     * @param valor
     *            el dato que se muestra
     */
    public CeldaExcelDTO(Object valor) {
        this(valor, TipoEstilo.CABECERA, false, 1, 1);
    }

    /**
     * Constructor en la que se insertan todos los parametros.
     * 
     * @param valor
     *            el dato que se muestra
     * @param estilo
     *            tipo de dato.
     * @param formula
     *            si tiene formula.
     * @param tamX
     *            cantidad de celdas que ocupa en horizontal.
     * @param tamY
     *            cantidad de celdas que ocupa en verticas.
     */
    public CeldaExcelDTO(Object valor, TipoEstilo estilo, Boolean formula, Integer tamX, Integer tamY) {
        this.valor = valor;
        this.estilo = estilo;
        this.formula = formula;
        this.tamX = tamX;
        this.tamY = tamY;
    }

    /**
     * @return the valor
     */
    public Object getValor() {
        return valor;
    }

    /**
     * @param valor
     *            the valor to set
     */
    public void setValor(Object valor) {
        this.valor = valor;
    }

    /**
     * @return the estilo
     */
    public TipoEstilo getEstilo() {
        return estilo;
    }

    /**
     * @param estilo
     *            the estilo to set
     */
    public void setEstilo(TipoEstilo estilo) {
        this.estilo = estilo;
    }

    /**
     * @return the formula
     */
    public Boolean isFormula() {
        return formula;
    }

    /**
     * @param formula
     *            the formula to set
     */
    public void setFormula(boolean formula) {
        this.formula = formula;
    }

    /**
     * @return the tamX
     */
    public Integer getTamX() {
        return tamX;
    }

    /**
     * @param tamX
     *            the tamX to set
     */
    public void setTamX(int tamX) {
        this.tamX = tamX;
    }

    /**
     * @return the tamY
     */
    public Integer getTamY() {
        return tamY;
    }

    /**
     * @param tamY
     *            the tamY to set
     */
    public void setTamY(int tamY) {
        this.tamY = tamY;
    }
}
