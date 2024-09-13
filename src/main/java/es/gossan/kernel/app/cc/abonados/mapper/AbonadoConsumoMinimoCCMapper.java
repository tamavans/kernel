package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadoConsumoMinimoCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadoConsumoMinimoCCMapper extends BaseMapperInterface<AbonadoConsumoMinimoCCDTO> {

    List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws GossanMapperException, SQLException;

    void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws GossanMapperException, SQLException;
}