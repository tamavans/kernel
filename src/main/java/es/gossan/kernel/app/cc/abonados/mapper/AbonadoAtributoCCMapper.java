package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadoAtributoCCMapper extends BaseMapperInterface<AbonadoAtributoCCDTO> {

    long exists(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAllByAttrib(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;
}