package es.gossan.kernel.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface DireccionClienteCCMapper extends BaseMapperInterface<DireccionClienteCCDTO> {

    List<Long> buscarDireccionUnica(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long tieneTipoDireccion(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;
}