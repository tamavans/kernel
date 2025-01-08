package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SignatureDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -4755193477127736054L;

    /**
     * Identificador numérico de la configuración del proceso de firma.
     */
    @JsonProperty("config_id")
    private Integer configId;

    /**
     * Referencia del cliente del proceso de firma.</br>
     * Esta referencia se facilitará como identificador único del proceso de firma. En caso que el campo auto_cancel de la configuración esté activado
     * y se indique una referencia existente, el proceso de firma anterior se cancelará automáticamente siempre que esté pendiente de firma.
     */
    @JsonProperty("contract_id")
    private String contractId;

    /**
     * Definición del nivel/orden de firma.</br>
     * Click&Sign permite definir distintos niveles de firma, y para cada uno de los niveles permite especificar el número deseado de firmantes y si
     * la firma debe ser mancomunada (se requiere que firmen todos los firmantes) o solidaria (se requiere que firmen uno o una parte de los
     * firmantes). Cuando se cierra un nivel, automaticamente se inicia el siguiente.</br>
     * Cabe destacar que el escenario habitual es un único nivel de firma y uno o varios firmantes mancomunados.
     */
    private List<LevelDTO> level;

    /**
     * Documentos a firmar en el proceso de firma. Adicionalmente, también podrán especificarse otros archivos que podrán ser adjuntados en los emails
     * configurados en el proceso de firma. Actualmente se permite un máximo de 20 archivos que en su conjunto no excedan 25 Mb's .
     */
    private List<FileDTO> file;

    /**
     * Identificador numérico del proceso de firma.
     */
    @JsonProperty("signature_id")
    private String signatureId;

    /**
     * Elemento que contiene los datos de los firmantes.
     */
    private List<SignatoryDTO> signatories;

    public SignatureDTO() {

    }

    public final Integer getConfigId() {
        return configId;
    }

    public final void setConfigId(Integer configId) {
        this.configId = configId;
    }

    public final String getContractId() {
        return contractId;
    }

    public final void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public final List<LevelDTO> getLevel() {
        return level;
    }

    public final void setLevel(List<LevelDTO> level) {
        this.level = level;
    }

    public final List<FileDTO> getFile() {
        return file;
    }

    public final void setFile(List<FileDTO> file) {
        this.file = file;
    }

    public final String getSignatureId() {
        return signatureId;
    }

    public final void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public final List<SignatoryDTO> getSignatories() {
        return signatories;
    }

    public final void setSignatories(List<SignatoryDTO> signatories) {
        this.signatories = signatories;
    }

}
