package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaqueteServicioMKMapper extends BaseMapperInterface<PaqueteServicioMKDTO> {

    Long existe(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void actualizarRegistroAnterior(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void borrarPorPaquete(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void borrarPorPaqueteServicio(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    List<PaqueteServicioMKDTO> findByAbonadoPackages(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;
}
