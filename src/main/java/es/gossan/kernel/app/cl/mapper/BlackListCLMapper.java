package es.gossan.kernel.app.cl.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface BlackListCLMapper extends BaseMapperInterface<BlackListCLDTO> {

    List<BlackListCLDTO> identificacionFiscalUnica(BlackListCLDTO dto) throws SQLException, GossanMapperException;

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws SQLException, GossanMapperException;
}
