package es.gossan.kernel.app.co.cobros.dto;

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;

public class CarteraUpdatePayInfoDTO {

    private CarteraCODTO cartera;
    private String newIban;
    private FormaPagoCODTO newFormaPago;

    public CarteraUpdatePayInfoDTO() {
    }

    public CarteraUpdatePayInfoDTO(CarteraCODTO cartera, String newIban) {
        this.cartera = cartera;
        this.newIban = newIban;
    }

    public CarteraUpdatePayInfoDTO(CarteraCODTO cartera, FormaPagoCODTO newFormaPago) {
        this.cartera = cartera;
        this.newFormaPago = newFormaPago;
    }

    public CarteraCODTO getCartera() {
        return cartera;
    }

    public void setCartera(CarteraCODTO cartera) {
        this.cartera = cartera;
    }

    public String getNewIban() {
        return newIban;
    }

    public void setNewIban(String newIban) {
        this.newIban = newIban;
    }

    public FormaPagoCODTO getNewFormaPago() {
        return newFormaPago;
    }

    public void setNewFormaPago(FormaPagoCODTO newFormaPago) {
        this.newFormaPago = newFormaPago;
    }

}
