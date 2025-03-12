package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface FormasPagoCOMapper extends BaseMapperInterface<FormaPagoCODTO> {

    Long erasable(FormaPagoCODTO dto) throws GossanMapperException, SQLException;
}