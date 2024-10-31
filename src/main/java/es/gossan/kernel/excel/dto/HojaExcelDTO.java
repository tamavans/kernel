package es.gossan.kernel.excel.dto;

import java.util.ArrayList;
import java.util.List;

public class HojaExcelDTO {
    /**
     * Atributo que indica el tipo de hoja a representar.
     */
    private TipoHojaEnum tipo;
    /**
     * Atributo nombre de la hoja.
     */
    private String nombre;
    /**
     * Atributo que contiene las filas de una hoja excel.
     */
    private List<FilaExcelDTO> filas;

    /**
     * @return the tipo
     */
    public TipoHojaEnum getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoHojaEnum tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre
     *            the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return the filas
     */
    public List<FilaExcelDTO> getFilas() {
        return filas;
    }

    /**
     * @param filas
     *            the filas to set
     */
    public void setFilas(List<FilaExcelDTO> filas) {
        this.filas = filas;
    }

    /**
     * Método que inserta filas en la hoja de exel.
     * 
     * @param fila
     *            valor para añadir a la hoja de estilo
     */
    public void addFila(FilaExcelDTO fila) {
        if (getFilas() == null) {
            setFilas(new ArrayList<FilaExcelDTO>());
        }
        getFilas().add(fila);
    }
}
