package es.gossan.kernel.excel.dto;

import java.util.ArrayList;
import java.util.List;

public class FilaExcelDTO {

    /**
     * Atributo que contiene, las celdas de una fila para un documento excel.
     */
    private List<CeldaExcelDTO> celdas;

    /**
     * @return the celdas
     */
    public List<CeldaExcelDTO> getCeldas() {
        return celdas;
    }

    /**
     * @param celdas
     *            the celdas to set
     */
    public void setCeldas(List<CeldaExcelDTO> celdas) {
        this.celdas = celdas;
    }

    /**
     * Inserta una celda en la lista de las celdas, en caso que la lista no esta inicializada la instaciamos previamente.
     * 
     * @param celda
     *            una celda para insertar en la lista.
     */
    public void addCelda(CeldaExcelDTO celda) {
        if (celdas == null) {
            celdas = new ArrayList<CeldaExcelDTO>();
        }
        celdas.add(celda);
    }

}
