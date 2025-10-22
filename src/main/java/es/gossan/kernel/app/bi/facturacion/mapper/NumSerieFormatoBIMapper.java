package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.model.bi.facturacion.NumSerieFormatoBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface NumSerieFormatoBIMapper extends BaseMapperInterface<NumSerieFormatoBIDTO> {

    Long exists(NumSerieFormatoBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(NumSerieFormatoBIDTO criteria) throws GossanMapperException, SQLException;
}
