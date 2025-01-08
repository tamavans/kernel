package es.gossan.kernel.app.it.lleidaNet.dto;

import java.util.List;

import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;

public class ResponseGetListConfigDTO extends ResponseDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8328930367030566828L;

    /**
     * Elemento que contiene las datos solicitado de la configuración del proceso de firma.
     */
    private List<ConfigDTO> config;

    public ResponseGetListConfigDTO() {

    }

    public List<ConfigDTO> getConfig() {
        return config;
    }

    public void setConfig(List<ConfigDTO> config) {
        this.config = config;
    }
}
