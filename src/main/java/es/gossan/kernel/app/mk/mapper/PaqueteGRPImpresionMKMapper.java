package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PaqueteGRPImpresionMKMapper extends BaseMapperInterface<PaqueteGRPImpresionMKDTO> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws SQLException, GossanMapperException;
}
