package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface NumSerieBIMapper extends BaseMapperInterface<NumSerieBIDTO> {

    Long exists(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

}
