package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVCATArticulosCCMapper extends BaseMapperInterface<IVCATArticulosCCDTO> {

    long exists(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

    long isUsed(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

}
