package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CargosBIMapper extends BaseMapperInterface<CargosBIDTO> {

    int rehabilitarAbonadoCargos(CargosBIDTO dto) throws SQLException, GossanMapperException;

    int cambiarAbonadoCliente(CargosBIDTO dto) throws SQLException, GossanMapperException;
}
