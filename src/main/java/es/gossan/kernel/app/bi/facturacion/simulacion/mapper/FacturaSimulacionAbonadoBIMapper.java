package es.gossan.kernel.app.bi.facturacion.simulacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionAbonadoBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionAbonadoBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionAbonadoBIMapper extends BaseMapperInterface<FacturaSimulacionAbonadoBIDTO> {

    int deleteAll() throws SQLException, GossanMapperException;
}