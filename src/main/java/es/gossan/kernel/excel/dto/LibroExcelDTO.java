package es.gossan.kernel.excel.dto;

import java.util.List;

public class LibroExcelDTO {

    /**
     * Atributo que contiene la lista de hojas excel, para un libro excel.
     */
    private List<HojaExcelDTO> listaHojas;

    /**
     * Atributo para el libro excel que indica si debe usar un template.
     */
    private boolean template;
    /**
     * Atributo que indica la ruta de la plantilla a utilizar en caso de venir indicado que usa un template.
     */
    private String url;

    /**
     * @return the template
     */
    public boolean isTemplate() {
        return template;
    }

    /**
     * @param template
     *            the template to set
     */
    public void setTemplate(boolean template) {
        this.template = template;
    }

    /**
     * @return the url
     */
    public String getUrl() {
        return url;
    }

    /**
     * @param url
     *            the url to set
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * @return the listaHojas
     */
    public List<HojaExcelDTO> getListaHojas() {
        return listaHojas;
    }

    /**
     * @param listaHojas
     *            the listaHojas to set
     */
    public void setListaHojas(List<HojaExcelDTO> listaHojas) {
        this.listaHojas = listaHojas;
    }
}
