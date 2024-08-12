package es.gossan.kernel.app.cc.atributos.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface GRPImpresionMapper extends BaseMapperInterface<GRPImpresionDTO> {

    Integer exists(GRPImpresionDTO criteria) throws GossanMapperException, SQLException;
}
