package es.gossan.kernel.app.it.lleidaNet.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SignatoryDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 8414158210636336046L;

    /**
     * Número de teléfono del firmante.</br>
     * Es obligatorio especificar este campo en caso de que en la configuración existan SMS's definidos. Número de teléfono del firmante en formato
     * internacional (es decir, con el signo + al principio del código de país).
     */
    private String phone;

    /**
     * Email del firmante.</br>
     * Es obligatorio especificar este campo en caso de que en la configuración existan Emails definidos.
     */
    private String email;

    /**
     * Nombre del destinatario del correo.</br>
     * Si se especifica, aparecerá en el saludo de las plantillas de correo correspondientes (start, otp y reminder).
     */
    private String name;

    /**
     * Apellido del destinatario del correo.</br>
     * Si se especifica, aparecerá en el saludo de las plantillas de correo correspondientes (start, otp y reminder).</br>
     * En caso de no especificarse ni #name# ni #surname#, seguirá apareciendo el correo electronico en el saludo inicial de las plantillas de correo
     * correspondientes (start, otp y reminder), como hasta el momento.
     */
    private String surname;

    /**
     * Opcional (obligatorio si se define el campo signature_position del elemento file).</br>
     * Identificador del firmante para el posicionamiento de su firma a través del objeto signature_position del elemento file.
     */
    @JsonProperty("position_id")
    private String positionId;

    public SignatoryDTO() {

    }

    /**
     * Identificador numérico del firmante.
     */
    @JsonProperty("signatory_id")
    private String signatoryId;

    public final String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        this.phone = phone;
    }

    public final String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        this.email = email;
    }

    public final String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = name;
    }

    public final String getSurname() {
        return surname;
    }

    public final void setSurname(String surname) {
        this.surname = surname;
    }

    public final String getSignatoryId() {
        return signatoryId;
    }

    public final void setSignatoryId(String signatoryId) {
        this.signatoryId = signatoryId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }
}
