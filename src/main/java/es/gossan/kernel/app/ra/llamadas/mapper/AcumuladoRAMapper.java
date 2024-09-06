package es.gossan.kernel.app.ra.llamadas.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AcumuladoRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AcumuladoRAMapper extends BaseMapperInterface<AcumuladoRADTO> {
    
    void cambiarAbonadoCliente(AcumuladoRADTO dto) throws SQLException, GossanMapperException;
}