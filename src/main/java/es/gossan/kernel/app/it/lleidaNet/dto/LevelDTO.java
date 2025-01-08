
package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LevelDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 6739646463557329112L;

    /**
     * Nivel/orden de firma.
     */
    @JsonProperty("level_order")
    private Integer levelOrder;

    /**
     * Definición de los firmantes.</br>
     * Cuando existen varios niveles de firma, aplicarán únicamente al nivel de firma especificado en level_order.
     */
    private List<SignatoryDTO> signatories;

    public LevelDTO() {

    }

    public final Integer getLevelOrder() {
        return levelOrder;
    }

    public final void setLevelOrder(Integer levelOrder) {
        this.levelOrder = levelOrder;
    }

    public final List<SignatoryDTO> getSignatories() {
        return signatories;
    }

    public final void setSignatories(List<SignatoryDTO> signatories) {
        this.signatories = signatories;
    }

}
