package es.gossan.kernel.app.bi.facturacion.simulacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionBIMapper extends BaseMapperInterface<FacturaSimulacionBIDTO> {

    Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    int deleteAll() throws SQLException, GossanMapperException;

    int deleteCiclo(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;

}