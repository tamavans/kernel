package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ZonaImpositivaBIMapper extends BaseMapperInterface<ZonaImpositivaBIDTO> {

    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws GossanMapperException, SQLException;
}