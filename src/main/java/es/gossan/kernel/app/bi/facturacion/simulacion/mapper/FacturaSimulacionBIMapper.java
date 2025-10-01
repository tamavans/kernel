package es.gossan.kernel.app.bi.facturacion.simulacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionCriteriaBIDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.v2.BaseMapperInterface;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionBIMapper extends BaseMapperInterface<FacturaSimulacionBIDTO, FacturaSimulacionCriteriaBIDTO> {

    Long facturasProcesadas(FacturaSimulacionCriteriaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    int deleteAll() throws SQLException, GossanMapperException;

    int deleteCiclo(FacturaSimulacionCriteriaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionCriteriaBIDTO dto) throws SQLException, GossanMapperException;

}