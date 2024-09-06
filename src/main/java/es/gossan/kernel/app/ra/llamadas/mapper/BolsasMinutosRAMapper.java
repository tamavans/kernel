package es.gossan.kernel.app.ra.llamadas.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio BolsasMinutosRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface BolsasMinutosRAMapper extends BaseMapperInterface<BolsasMinutosRADTO> {

    void cambiarAbonadoCliente(BolsasMinutosRADTO dto) throws SQLException, GossanMapperException;
}