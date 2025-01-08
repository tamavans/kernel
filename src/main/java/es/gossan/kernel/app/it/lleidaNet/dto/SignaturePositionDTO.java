package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SignaturePositionDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5760662817661745267L;

    /**
     * Identificador del firmante para la colocación de la firma. Se corresponde con la etiqueta position_id definida dentro del elemento signatories.
     */
    @JsonProperty("signatory_position_id")
    private String signatoryPositionId;

    /**
     * Posibles valores "all", "last", "others" o el número de la página.</br>
     * Página donde se colocará la firma. Permite indicar el número de página (por ejemplo, la "3") o las opciones predefinidas "last" (última
     * página), "all" (en todas las páginas), y "others" (páginas donde no se haya definido donde colocar la firma). Si se define la opción "all" no
     * es posible utilizar la opción "others". Si el número de página referencia una página inexistente en el documento, no se generará el estampado
     * de las firmas del documento.
     */
    private String page;

    /**
     * Posición de la página donde se colocará la firma respeto al eje x. Coordenada horizontal indicada en milímetros respecto al margen izquierdo de
     * la página. Si la coordenada x referencia una posición fuera de la página del documento, la firma se colocará en la posición por defecto (margen
     * inferior derecho).
     */
    private Float x;

    /**
     * Posición de la página donde se colocará la firma respeto al eje y. Coordenada vertical indicada en milímetros respecto al margen superior de la
     * página. Si la coordenada y referencia una posición fuera de la página del documento, la firma se colocará en la posición por defecto (margen
     * inferior derecho).
     */
    private Float y;

    /**
     * Valor por defecto: 20 | Valor mínimo: 20 | Opcional.</br>
     * Altura máxima de la firma indicada en milímetros, respecto a la posición (x,y), hacía abajo.
     */
    private Float height;

    /**
     * Valor por defecto: 30 | Valor mínimo: 20 | Opcional Ancho máximo de la firma indicada en milímetros, respecto a la posición (x,y), hacía la
     * derecha.
     */
    private Float width;

    /**
     * Posibles valores 0, 90, 180, 270 | Valor por defecto 0 | Opcional Rotación de la firma.
     */
    private Integer rotation;

    public SignaturePositionDTO() {

    }

    public String getSignatoryPositionId() {
        return signatoryPositionId;
    }

    public void setSignatoryPositionId(String signatoryPositionId) {
        this.signatoryPositionId = signatoryPositionId;
    }

    public Float getX() {
        return x;
    }

    public void setX(Float x) {
        this.x = x;
    }

    public Float getY() {
        return y;
    }

    public void setY(Float y) {
        this.y = y;
    }

    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    public Float getWidth() {
        return width;
    }

    public void setWidth(Float width) {
        this.width = width;
    }

    public Integer getRotation() {
        return rotation;
    }

    public void setRotation(Integer rotation) {
        this.rotation = rotation;
    }

    public String getPage() {
        return page;
    }

    public void setPage(String page) {
        this.page = page;
    }
}
