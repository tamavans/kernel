package es.gossan.kernel.app.ra.llamadas.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AnomaliaRA. *
 * 
 * @author jmsanchezmartagon *
 */
public interface AnomaliaRAMapper extends BaseMapperInterface<AnomaliaRADTO> {

    /**
     * Crear una anomalia a partir del código del cliente
     */
    void crearAnomaliaCliente(AnomaliaRADTO dto) throws SQLException, GossanMapperException;

    Date findIniLlamada(AnomaliaRADTO dto) throws SQLException, GossanMapperException;

    Long consultaTotalAnomalias(AnomaliaRADTO dto) throws SQLException, GossanMapperException;

    int prepararRetasaPorBloques(AnomaliaRADTO dto) throws SQLException, GossanMapperException;

    List<AnomaliaRADTO> obtenerCarriers(AnomaliaRADTO dto) throws SQLException, GossanMapperException;

    List<AnomaliaRADTO> consultaAgrupadaAnomalias(AnomaliaRADTO dto) throws SQLException, GossanMapperException;
}