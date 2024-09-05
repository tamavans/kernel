package es.gossan.kernel.app.bi.process.dto;

import java.util.List;

public class ProcessDTO {

    private List<String> datos;
    private List<STRegCargos> cargos;

    public ProcessDTO() {
        // No hacemos nada
    }

    public List<String> getDatos() {
        return datos;
    }

    public void setDatos(List<String> datos) {
        this.datos = datos;
    }

    public List<STRegCargos> getCargos() {
        return cargos;
    }

    public void setCargos(List<STRegCargos> cargos) {
        this.cargos = cargos;
    }

}
