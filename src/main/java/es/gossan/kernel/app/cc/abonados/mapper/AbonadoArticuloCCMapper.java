package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadoArticuloCCMapper extends BaseMapperInterface<AbonadoArticuloCCDTO> {

    long existeAbonadoArticulo(AbonadoArticuloCCDTO abonado) throws SQLException, GossanMapperException;

    void actualizarProcesoEnvio(AbonadoArticuloCCDTO abonado) throws SQLException, GossanMapperException;

    List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws SQLException, GossanMapperException;
}
