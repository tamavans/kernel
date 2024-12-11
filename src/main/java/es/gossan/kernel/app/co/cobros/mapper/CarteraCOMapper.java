package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.kernel.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CarteraCOMapper extends BaseMapperInterface<CarteraCODTO> {

    List<CarteraCODTO> findCSBExtraordinario(CarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * actualiza sólo el indicador de remesa express
     * 
     * @param dto
     *            sera obligatorio informar los campos numFacturaInterno e indRemesaExpress
     */
    void updateCSBExtra(CarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve la deuda total del cliente.
     * 
     * @param dto
     *            obligatorio informar el codigo del cliente.
     */
    Double deudaTotalCliente(CarteraCODTO dto) throws SQLException, GossanMapperException;

    String obtenerCCCPorDefecto(CarteraCODTO dto) throws SQLException, GossanMapperException;

    Long obtenerCodN19FormaPago(CarteraCODTO dto) throws SQLException, GossanMapperException;

    Double obtenerImporteClienteCartera(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void updateDevolucion(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void deleteByIntroCartera(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void updateCambioFactura(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void updateImporte(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> obtenerDatosPago(CarteraCODTO dto) throws SQLException, GossanMapperException;

    Long obtenerIdentifRefinanciacion() throws SQLException, GossanMapperException;

    Long existeEnCarteraPorNumFactInterno(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> obtenerAbonoCarteraPorIDFactura(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> obtenerAbonoCarteraPorCliente(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> obtenerDarkSideCarteraPorCliente(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> sepa(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> remesaStripe(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> enviarFacturasElectronicas(CarteraCODTO dto) throws SQLException, GossanMapperException;

    List<CarteraCODTO> cargoEnTarjeta(CarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Actualiza la fecha de generación, sólo será obligatorio el id
     */
    void updateFechaGeneracionCartera(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void addCargo(CarteraCODTO dto) throws SQLException, GossanMapperException;

    void changeIBAN(CarteraUpdatePayInfoDTO dto) throws SQLException, GossanMapperException;

    void changeFormaPago(CarteraUpdatePayInfoDTO dto) throws SQLException, GossanMapperException;
}