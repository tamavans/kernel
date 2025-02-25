package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.co.cobros.CtasPagosCODTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CtasPagosCOMapper extends BaseMapperInterface<CtasPagosCODTO> {

    Long existsName(CtasPagosCODTO dto) throws SQLException, GossanMapperException;

    Long existsId(CtasPagosCODTO dto) throws SQLException, GossanMapperException;

}
