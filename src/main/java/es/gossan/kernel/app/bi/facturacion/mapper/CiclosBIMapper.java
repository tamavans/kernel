package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CiclosBIMapper extends BaseMapperInterface<CiclosBIDTO> {

    Long validarBorrado(CiclosBIDTO dto) throws SQLException, GossanMapperException;

}
