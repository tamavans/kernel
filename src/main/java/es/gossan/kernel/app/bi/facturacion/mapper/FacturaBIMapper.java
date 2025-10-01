package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.FacturaBICriteriaDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.v2.BaseMapperInterface;

public interface FacturaBIMapper extends BaseMapperInterface<FacturaBIDTO, FacturaBICriteriaDTO> {

    Long numEjecucion() throws SQLException, GossanMapperException;

    Long facturasProcesadas(FacturaBICriteriaDTO dto) throws SQLException, GossanMapperException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarDatosFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBICriteriaDTO dto) throws SQLException, GossanMapperException;

    void actualizarPasoACobros(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long validarDescargaFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasEnRemesas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasCanceladas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarCambioCliente(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long totalFacturasFormatoSII(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    int actualizarFacturasLibroIva(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO totalesFacturas(FacturaBICriteriaDTO dto) throws SQLException, GossanMapperException;

    void actualizarObservaciones(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarVerifactuRemisionEstado(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarVerifactuRegistroEstado(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarVerifactuRequerimientoEstado(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Integer erasable(FacturaBIDTO dto) throws GossanMapperException, SQLException;

    void actualizarNumFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;
}