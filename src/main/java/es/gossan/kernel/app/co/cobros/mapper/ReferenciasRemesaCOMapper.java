package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ReferenciasRemesaCOMapper extends BaseMapperInterface<ReferenciasRemesaCODTO> {
    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    int tipoCliente(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    int actualizaMandato(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;
}
