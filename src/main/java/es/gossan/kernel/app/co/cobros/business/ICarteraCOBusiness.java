package es.gossan.kernel.app.co.cobros.business;

import java.util.List;

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.kernel.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.kernel.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICarteraCOBusiness extends IBasicBusiness<CarteraCODTO, CarteraCOMapper> {
    /**
     * Devuelve un lisatdo de deduda, cliente, titular
     */
    List<CarteraCODTO> findCSBExtraordinario(CarteraCODTO dto) throws BusinessException;

    /**
     * Actualiza el indicador indRemesaExpress
     */
    void updateCSBExtra(List<CarteraCODTO> dtos) throws BusinessException, ApiException;

    /**
     * Devuelve la deuda total del cliente.
     */
    Double deudaTotalCliente(CarteraCODTO dto) throws BusinessException, ApiException;

    Double obtenerImporteClienteCartera(CarteraCODTO dto) throws BusinessException, ApiException;

    void updateDevolucion(CarteraCODTO dto) throws BusinessException, ApiException;

    void deleteByIntroCartera(CarteraCODTO dto) throws BusinessException, ApiException;

    void updateCambioFactura(CarteraCODTO dto) throws BusinessException, ApiException;

    void updateImporte(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> obtenerDatosPago(CarteraCODTO dto) throws BusinessException, ApiException;

    Long obtenerIdentificadorRefinanciacion() throws BusinessException;

    Long existeEnCarteraPorNumFactInterno(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> obtenerAbonoCarteraPorIDFactura(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> obtenerAbonoCarteraPorCliente(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> obtenerDarkSideCarteraPorCliente(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> sepa(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> cargoEnTarjeta(CarteraCODTO dto) throws BusinessException, ApiException;

    void updateFechaGeneracionCartera(CarteraCODTO dto) throws BusinessException, ApiException;

    void addCargo(CarteraCODTO dto) throws BusinessException, ApiException;

    List<CarteraCODTO> remesaStripe(CarteraCODTO dto) throws BusinessException, ApiException;

    void cambiarSistemaPago(CarteraCODTO dto) throws BusinessException, RuleException, ApiException;

    void changeIBAN(CarteraUpdatePayInfoDTO dto) throws BusinessException;

    void changeFormaPago(CarteraUpdatePayInfoDTO dto) throws BusinessException;

    List<CarteraCODTO> enviarFacturasElectronicas(CarteraCODTO dto) throws BusinessException, ApiException;
}