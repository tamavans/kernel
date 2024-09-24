package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.co.cobros.PayLogCODTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PayLogCOMapper extends BaseMapperInterface<PayLogCODTO> {

    Long estado(PayLogCODTO dto) throws GossanMapperException, SQLException;

    PayLogCODTO getByOrder(PayLogCODTO dto) throws GossanMapperException, SQLException;

    Long newOrder() throws GossanMapperException, SQLException;
}