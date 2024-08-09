package es.gossan.kernel.app.cc.atributos.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CATClienteMapper extends BaseMapperInterface<CATClienteDTO> {

    Integer exists(CATClienteDTO criteria) throws GossanMapperException, SQLException;

    CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws GossanMapperException, SQLException;

    CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws GossanMapperException, SQLException;
}
